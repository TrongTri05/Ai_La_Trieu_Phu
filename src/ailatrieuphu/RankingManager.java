/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package ailatrieuphu;

import java.io.*;
import java.util.*;

public class RankingManager {

    private static final String FILE_NAME = "ranking.txt";

    public static void saveResult(PlayerResult result) {
        List<PlayerResult> list = loadRankings(); // Đọc danh sách hiện có
        list.add(result); // Thêm kết quả mới

        // Sắp xếp theo số câu đúng giảm dần (bạn có thể thay bằng getMoney nếu muốn)
        list.sort(Comparator.comparingInt(PlayerResult::getAnswered).reversed());

        // Giữ lại tối đa 10 người
        if (list.size() > 10) {
            list = list.subList(0, 10);
        }

        // Ghi lại toàn bộ danh sách mới vào file
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (PlayerResult r : list) {
                out.printf("%d,%s,%d,%d%n", r.getId(), r.getName(), r.getAnswered(), r.getMoney());
            }
        } catch (IOException e) {
            System.err.println("Lỗi khi ghi file ranking: " + e.getMessage());
        }
    }

    public static List<PlayerResult> loadRankings() {
        List<PlayerResult> list = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                int id = Integer.parseInt(parts[0]);
                String name = parts[1];
                int answered = Integer.parseInt(parts[2]);
                int money = Integer.parseInt(parts[3]);
                list.add(new PlayerResult(id, name, answered, money));
            }
        } catch (IOException e) {
            System.err.println("Lỗi khi đọc file ranking: " + e.getMessage());
        }
        return list;
    }

    public static int getNextId() {
        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader("ranking.txt"))) {
            while (reader.readLine() != null) {
                count++;
            }
        } catch (IOException e) {
            System.err.println("Không thể đọc file ranking.txt: " + e.getMessage());
        }
        return count + 1;
    }

}
