package com.bajaj;

import java.net.HttpURLConnection;
import java.net.URL;
import java.io.*;
import java.util.*;

import com.fasterxml.jackson.databind.ObjectMapper;

public class App {

    private static final String GET_URL =
            "https://devapigw.vidalhealthtpa.com/srm-quiz-task/quiz/messages";

    private static final String POST_URL =
            "https://devapigw.vidalhealthtpa.com/srm-quiz-task/quiz/submit";

    public static void main(String[] args) {

        String regNo = "RA2311026010838";

        Set<String> processed = new HashSet<>();
        Map<String, Integer> scores = new HashMap<>();

        ObjectMapper mapper = new ObjectMapper();

        try {
            for (int poll = 0; poll < 10; poll++) {

                String response = fetch(regNo, poll);

                Map<String, Object> json = mapper.readValue(response, Map.class);
                List<Map<String, Object>> events =
                        (List<Map<String, Object>>) json.get("events");

                for (Map<String, Object> event : events) {

                    String key = event.get("roundId") + "_" + event.get("participant");

                    if (processed.contains(key)) continue;

                    processed.add(key);

                    String name = (String) event.get("participant");
                    int score = (int) event.get("score");

                    scores.put(name, scores.getOrDefault(name, 0) + score);
                }

                System.out.println("Poll " + poll + " done");
                Thread.sleep(5000); // required delay
            }

            List<Map<String, Object>> leaderboard = buildLeaderboard(scores);

            printLeaderboard(leaderboard);

            submit(regNo, leaderboard, mapper);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ✅ Updated fetch method (handles 503 simply)
    private static String fetch(String regNo, int poll) throws Exception {

        URL url = new URL(GET_URL + "?regNo=" + regNo + "&poll=" + poll);

        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        int status = conn.getResponseCode();

        if (status != 200) {
            System.out.println("Server busy at poll " + poll + ", retrying...");
            Thread.sleep(5000);
            return fetch(regNo, poll); // retry same poll
        }

        BufferedReader reader =
                new BufferedReader(new InputStreamReader(conn.getInputStream()));

        StringBuilder res = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            res.append(line);
        }

        reader.close();
        return res.toString();
    }

    private static List<Map<String, Object>> buildLeaderboard(Map<String, Integer> scores) {

        List<Map<String, Object>> list = new ArrayList<>();

        for (Map.Entry<String, Integer> e : scores.entrySet()) {
            Map<String, Object> obj = new HashMap<>();
            obj.put("participant", e.getKey());
            obj.put("totalScore", e.getValue());
            list.add(obj);
        }

        list.sort((a, b) -> (int)b.get("totalScore") - (int)a.get("totalScore"));
        return list;
    }

    private static void printLeaderboard(List<Map<String, Object>> list) {

        int total = 0;

        System.out.println("\nLeaderboard:");
        for (Map<String, Object> e : list) {
            System.out.println(e.get("participant") + " : " + e.get("totalScore"));
            total += (int) e.get("totalScore");
        }

        System.out.println("Total Score: " + total);
    }

    private static void submit(String regNo,
                               List<Map<String, Object>> leaderboard,
                               ObjectMapper mapper) throws Exception {

        Map<String, Object> body = new HashMap<>();
        body.put("regNo", regNo);
        body.put("leaderboard", leaderboard);

        String json = mapper.writeValueAsString(body);

        URL url = new URL(POST_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);

        OutputStream os = conn.getOutputStream();
        os.write(json.getBytes());
        os.flush();
        os.close();

        BufferedReader reader =
                new BufferedReader(new InputStreamReader(conn.getInputStream()));

        String line;
        StringBuilder res = new StringBuilder();

        while ((line = reader.readLine()) != null) {
            res.append(line);
        }

        reader.close();

        System.out.println("\nSubmission Response:");
        System.out.println(res.toString());
    }
}