package main;

import javax.swing.*;

public class Main {
    public static  void main(String[] args) {

        // creating frame
        JFrame window = new JFrame();
        window.setTitle("Cloudy With a Chance of Meatfall");
        window.setResizable(false);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // add panel
        GamePanel panel = new GamePanel();
        window.add(panel);
        window.pack();

        // enable window
        window.setLocationRelativeTo(null); // center of screen
        window.setVisible(true);

        // start loop
        panel.startGameThread();
    }
}