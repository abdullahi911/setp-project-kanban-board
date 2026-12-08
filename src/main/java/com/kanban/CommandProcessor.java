package com.kanban;

import java.util.List;

/** Turns one line of CLI input into one block of friendly output text (REQ-14). */
public class CommandProcessor {

    private final BoardService service;
    private final Palette palette;

    public CommandProcessor(BoardService service) {
        this(service, Palette.PLAIN);
    }

    public CommandProcessor(BoardService service, Palette palette) {
        this.service = service;
        this.palette = palette;
    }

    public String execute(String line) {
        if (line == null || line.trim().isEmpty()) {
            return "";
        }
        String[] parts = line.trim().split("\\s+", 2);
        String command = parts[0].toLowerCase();
        String args = parts.length > 1 ? parts[1].trim() : "";

        try {
            switch (command) {
                case "add":
                    return add(args);
                case "list":
                    return list(args);
                case "move":
                    return move(args);
                case "delete":
                    return delete(args);
                case "help":
                    return help();
                default:
                    return palette.error("I don't know '" + command + "'. Type help to see what I can do.");
            }
        } catch (TaskNotFoundException e) {
            return palette.error("I can't find task #" + e.getId() + ".");
        } catch (IllegalArgumentException e) {
            return palette.error(e.getMessage());
        }
    }

    private String add(String title) {
        if (title.isEmpty()) {
            throw new IllegalArgumentException("Give the task a title, e.g. add Buy milk.");
        }
        Task task = service.createTask(title, "");
        return palette.ok("Added ") + ref(task) + " to " + column(TaskStatus.TODO) + ".";
    }

    private String move(String args) {
        String[] parts = args.split("\\s+", 2);
        if (parts.length < 2) {
            throw new IllegalArgumentException("Try: move <id> <todo | in-progress | done>");
        }
        Task task = service.getTask(parseId(parts[0]));
        TaskStatus target = TaskStatus.parse(parts[1]);
        try {
            service.moveTask(task.getId(), target);
        } catch (InvalidTransitionException e) {
            return palette.error(explain(task, e));
        }
        return palette.ok("Moved ") + ref(task) + " to " + column(target) + ".";
    }

    private String delete(String args) {
        Task task = service.getTask(parseId(args));
        service.deleteTask(task.getId());
        return palette.ok("Deleted ") + ref(task) + ".";
    }

    private String list(String args) {
        if (!args.isEmpty()) {
            return render(TaskStatus.parse(args));
        }
        StringBuilder sb = new StringBuilder();
        for (TaskStatus status : TaskStatus.values()) {
            if (sb.length() > 0) {
                sb.append("\n");
            }
            sb.append(render(status));
        }
        return sb.toString();
    }

    private String render(TaskStatus status) {
        List<Task> tasks = service.listTasks(status);
        StringBuilder sb = new StringBuilder();
        sb.append(palette.status(status, Palette.symbol(status) + " " + status.getLabel()))
                .append(palette.dim(" (" + tasks.size() + ")"));
        if (tasks.isEmpty()) {
            sb.append("\n   ").append(palette.dim("nothing here"));
        }
        for (Task t : tasks) {
            sb.append("\n   ").append(palette.dim("#" + t.getId())).append("  ").append(t.getTitle());
        }
        return sb.toString();
    }

    private String help() {
        return palette.bold("What I can do") + "\n"
                + "  add <title>          new task in To-Do\n"
                + "  list [column]        show the board\n"
                + "  move <id> <column>   todo | in-progress | done\n"
                + "  delete <id>          remove a task\n"
                + "  help                 this list\n"
                + "  quit                 leave";
    }

    private String explain(Task task, InvalidTransitionException e) {
        String name = "\"" + task.getTitle() + "\"";
        if (e.getFrom() == e.getTo()) {
            return name + " is already in " + e.getFrom().getLabel() + ".";
        }
        String hint = e.getTo() == TaskStatus.DONE ? "Start it first." : "Reopen it as In Progress first.";
        return name + " can't jump straight from " + e.getFrom().getLabel() + " to "
                + e.getTo().getLabel() + ". " + hint;
    }

    private String ref(Task task) {
        return palette.dim("#" + task.getId()) + " \"" + task.getTitle() + "\"";
    }

    private String column(TaskStatus status) {
        return palette.status(status, status.getLabel());
    }

    private long parseId(String text) {
        try {
            return Long.parseLong(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + text + "' isn't a task number.");
        }
    }
}
