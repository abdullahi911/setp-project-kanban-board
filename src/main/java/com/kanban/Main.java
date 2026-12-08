package com.kanban;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Palette palette = Palette.detect();
        CommandProcessor processor =
                new CommandProcessor(new BoardService(new InMemoryTaskRepository()), palette);

        System.out.println(palette.bold("Kanban Board") + palette.dim("  ·  type help to get started"));
        try (Scanner in = new Scanner(System.in)) {
            while (true) {
                System.out.print(palette.dim("› "));
                if (!in.hasNextLine()) {
                    break;
                }
                String line = in.nextLine();
                String cmd = line.trim().toLowerCase();
                if (cmd.equals("quit") || cmd.equals("exit")) {
                    break;
                }
                String out = processor.execute(line);
                if (!out.isEmpty()) {
                    System.out.println(out);
                }
            }
        }
        System.out.println(palette.dim("See you soon."));
    }
}
