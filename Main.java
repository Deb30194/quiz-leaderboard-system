
import java.io.*;
import java.net.*;
import java.util.*;

class Event {
    public String roundId;
    public String participant;
    public int score;
}

public class Main {
    public static void main(String[] args) throws Exception {

        String regNo = "2024CS101";

        List<Event> allEvents = new ArrayList<>();

        // STEP 1: CALL API 10 TIMES
        for (int i = 0; i < 10; i++) {

            String urlStr = "https://devapigw.vidalhealthtpa.com/srm-quiz-task/quiz/messages?regNo=" + regNo + "&poll=" + i;

            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;

            while ((line = br.readLine()) != null) {
                response.append(line);
            }

            br.close();

            // VERY SIMPLE JSON PARSE (manual)
            String json = response.toString();

            // extract events manually
            String[] parts = json.split("\\{");

            for (String part : parts) {
                if (part.contains("roundId")) {

                    String roundId = part.split("\"roundId\":\"")[1].split("\"")[0];
                    String participant = part.split("\"participant\":\"")[1].split("\"")[0];
                    int score = Integer.parseInt(part.split("\"score\":")[1].split("}")[0].trim());

                    Event e = new Event();
                    e.roundId = roundId;
                    e.participant = participant;
                    e.score = score;

                    allEvents.add(e);
                }
            }

            System.out.println("Poll " + i + " done");

            Thread.sleep(5000); // MUST
        }

        // STEP 2: REMOVE DUPLICATES
        Set<String> seen = new HashSet<>();
        List<Event> uniqueEvents = new ArrayList<>();

        for (Event e : allEvents) {
            String key = e.roundId + "_" + e.participant;

            if (!seen.contains(key)) {
                seen.add(key);
                uniqueEvents.add(e);
            }
        }

        // STEP 3: CALCULATE TOTAL
        Map<String, Integer> scores = new HashMap<>();

        for (Event e : uniqueEvents) {
            scores.put(e.participant,
                    scores.getOrDefault(e.participant, 0) + e.score);
        }

        // STEP 4: SORT
        List<Map.Entry<String, Integer>> leaderboard = new ArrayList<>(scores.entrySet());

        leaderboard.sort((a, b) -> b.getValue() - a.getValue());

        // STEP 5: PRINT
        int total = 0;

        System.out.println("\nLeaderboard:");
        for (var entry : leaderboard) {
            System.out.println(entry.getKey() + " -> " + entry.getValue());
            total += entry.getValue();
        }

        System.out.println("Total Score: " + total);
    }
}