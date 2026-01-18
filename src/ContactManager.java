import java.io.*;
import java.nio.file.*;
import java.util.*;

public class ContactManager {

    private static final String DATA_FILE = "data/contacts.csv";

    static class Contact {
        int id;
        String name;
        String phone;
        String email;

        Contact(int id, String name, String phone, String email) {
            this.id = id;
            this.name = name;
            this.phone = phone;
            this.email = email;
        }
    }

    private static void ensureDataFile() throws IOException {
        Path p = Paths.get(DATA_FILE);
        if (!Files.exists(p)) {
            Files.createDirectories(p.getParent());
            Files.write(p, Arrays.asList("id,name,phone,email"), StandardOpenOption.CREATE);
        }
    }

    private static List<Contact> loadContacts() throws IOException {
        ensureDataFile();
        List<String> lines = Files.readAllLines(Paths.get(DATA_FILE));
        List<Contact> contacts = new ArrayList<>();

        // skip header
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;

            // CSV is simple here . we escape commas by disallowing them
            String[] parts = line.split(",", -1);
            if (parts.length < 4) continue;

            int id = Integer.parseInt(parts[0]);
            contacts.add(new Contact(id, parts[1], parts[2], parts[3]));
        }
        return contacts;
    }

    private static void saveContacts(List<Contact> contacts) throws IOException {
        ensureDataFile();
        List<String> out = new ArrayList<>();
        out.add("id,name,phone,email");
        for (Contact c : contacts) {
            out.add(c.id + "," + c.name + "," + c.phone + "," + c.email);
        }
        Files.write(Paths.get(DATA_FILE), out, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.CREATE);
    }

    private static int nextId(List<Contact> contacts) {
        int max = 0;
        for (Contact c : contacts) max = Math.max(max, c.id);
        return max + 1;
    }

    private static void printUsage() {
        System.out.println("Java Contact Manager (CLI)");
        System.out.println("Usage:");
        System.out.println("  java ContactManager add \"Name\" \"Phone\" \"Email\"");
        System.out.println("  java ContactManager list");
        System.out.println("  java ContactManager search \"query\"");
        System.out.println("  java ContactManager delete <id>");
        System.out.println("");
        System.out.println("Data file: " + DATA_FILE);
    }

    private static boolean containsIgnoreCase(String text, String q) {
        return text.toLowerCase().contains(q.toLowerCase());
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            printUsage();
            return;
        }

        String cmd = args[0].toLowerCase();
        List<Contact> contacts = loadContacts();

        switch (cmd) {
            case "add": {
                if (args.length < 4) {
                    System.out.println("Error: add requires name, phone, email");
                    printUsage();
                    return;
                }
                String name = args[1].trim();
                String phone = args[2].trim();
                String email = args[3].trim();

                if (name.contains(",") || phone.contains(",") || email.contains(",")) {
                    System.out.println("Error: commas are not allowed in fields (CSV safe).");
                    return;
                }

                int id = nextId(contacts);
                contacts.add(new Contact(id, name, phone, email));
                saveContacts(contacts);
                System.out.println("Added contact: [" + id + "] " + name + " . " + phone + " . " + email);
                break;
            }

            case "list": {
                if (contacts.isEmpty()) {
                    System.out.println("No contacts yet.");
                    return;
                }
                for (Contact c : contacts) {
                    System.out.println("[" + c.id + "] " + c.name + " . " + c.phone + " . " + c.email);
                }
                break;
            }

            case "search": {
                if (args.length < 2) {
                    System.out.println("Error: search requires a query");
                    return;
                }
                String q = args[1].trim();
                int found = 0;
                for (Contact c : contacts) {
                    if (containsIgnoreCase(c.name, q) || containsIgnoreCase(c.email, q) || containsIgnoreCase(c.phone, q)) {
                        System.out.println("[" + c.id + "] " + c.name + " . " + c.phone + " . " + c.email);
                        found++;
                    }
                }
                if (found == 0) System.out.println("No matches for: " + q);
                break;
            }

            case "delete": {
                if (args.length < 2) {
                    System.out.println("Error: delete requires an id");
                    return;
                }
                int id = Integer.parseInt(args[1]);
                boolean removed = contacts.removeIf(c -> c.id == id);
                if (!removed) {
                    System.out.println("No contact with id: " + id);
                    return;
                }
                saveContacts(contacts);
                System.out.println("Deleted contact id: " + id);
                break;
            }

            default:
                System.out.println("Unknown command: " + cmd);
                printUsage();
        }
    }
}
