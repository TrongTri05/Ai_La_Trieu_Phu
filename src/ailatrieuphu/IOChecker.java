/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package ailatrieuphu;

import java.util.Scanner;
import java.util.Set;

/**
 * Lớp kiểm tra và bắt buộc nhập lại nếu input không hợp lệ.
 */
public class IOChecker {
    private Scanner scanner;

    public IOChecker(Scanner scanner) {
        this.scanner = scanner;
    }

    /**
     * Đọc một số nguyên từ bàn phím, bắt nhập lại nếu sai.
     * @param prompt Lời nhắc
     * @param min Giá trị nhỏ nhất
     * @param max Giá trị lớn nhất
     * @return Số nguyên hợp lệ
     */
    public int readInt(String prompt, int min, int max) {
        int value;
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                } else {
                    System.out.println("⚠️ Giá trị phải trong khoảng " + min + " đến " + max);
                }
            } catch (NumberFormatException e) {
                System.out.println("⚠️ Vui lòng nhập một số nguyên.");
            }
        }
    }

    /**
     * Đọc chuỗi và chỉ chấp nhận các giá trị trong tập cho phép.
     * @param prompt Lời nhắc
     * @param validInputs Tập hợp lựa chọn hợp lệ (ví dụ: {"A", "B", "C", "D", "H", "G"})
     * @return Chuỗi đã kiểm tra
     */
    public String readOption(String prompt, Set<String> validInputs) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toUpperCase();
            if (validInputs.contains(input)) {
                return input;
            } else {
                System.out.println("⚠️ Lựa chọn không hợp lệ. Vui lòng chọn lại.");
            }
        }
    }
}

