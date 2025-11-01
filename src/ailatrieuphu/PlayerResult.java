/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package ailatrieuphu;

public class PlayerResult {
    private int id;
    private String name;
    private int answered;
    private int money;

    public PlayerResult(int id, String name, int answered, int money) {
        this.id = id;
        this.name = name;
        this.answered = answered;
        this.money = money;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getAnswered() { return answered; }
    public int getMoney() { return money; }
}
