package com.boardr.util;

import com.boardr.model.Listing;
import com.boardr.model.Message;
import com.boardr.model.User;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DataManager {

    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = DATA_DIR + "/users.csv";
    private static final String LISTINGS_FILE = DATA_DIR + "/listings.csv";
    private static final String MESSAGES_FILE = DATA_DIR + "/messages.csv";

    public static void initialize() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
            Files.createDirectories(Paths.get("images/listings"));
            Files.createDirectories(Paths.get("images/profiles"));

            if (!Files.exists(Paths.get(USERS_FILE))) {
                seedUsers();
            }
            if (!Files.exists(Paths.get(LISTINGS_FILE))) {
                seedListings();
            }
            if (!Files.exists(Paths.get(MESSAGES_FILE))) {
                Files.createFile(Paths.get(MESSAGES_FILE));
                seedMessages();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ========== USERS ==========

    private static void seedUsers() throws IOException {
        List<String> lines = new ArrayList<>();
        // Landlords
        lines.add("Kenneth Gwapo,kenneth@boardr.com,password123,Landlord,profiles/kenneth.png");
        lines.add("Matoy Tubal,matoy@boardr.com,password123,Landlord,profiles/matoy.png");
        lines.add("Inday Sara,inday@boardr.com,password123,Landlord,profiles/inday.png");
        // Tenants
        lines.add("Oni Chan,oni@boardr.com,password123,Tenant,profiles/oni.png");
        lines.add("Khafoi Nhakou,khafoi@boardr.com,password123,Tenant,profiles/khafoi.png");
        lines.add("Almo Rhanas,almo@boardr.com,password123,Tenant,profiles/almo.png");
        Files.write(Paths.get(USERS_FILE), lines);
    }

    public static List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(Paths.get(USERS_FILE));
            for (String line : lines) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(",", 5);
                if (p.length >= 4) {
                    users.add(new User(p[0], p[1], p[2], p[3], p.length >= 5 ? p[4] : ""));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return users;
    }

    public static User findUser(String email, String password) {
        return getAllUsers().stream()
            .filter(u -> u.getEmail().equalsIgnoreCase(email) && u.getPassword().equals(password))
            .findFirst().orElse(null);
    }

    public static User findUserByEmail(String email) {
        return getAllUsers().stream()
            .filter(u -> u.getEmail().equalsIgnoreCase(email))
            .findFirst().orElse(null);
    }

    public static boolean emailExists(String email) {
        return getAllUsers().stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(email));
    }

    public static void registerUser(User user) {
        try {
            String line = user.getName() + "," + user.getEmail() + "," + user.getPassword()
                + "," + user.getRole() + "," + user.getProfileImage();
            Files.write(Paths.get(USERS_FILE), (line + System.lineSeparator()).getBytes(),
                StandardOpenOption.APPEND);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ========== LISTINGS ==========

    private static void seedListings() throws IOException {
        List<String> lines = new ArrayList<>();
        // id,name,landlordEmail,barangay,roomType,price,description,amenities,genderPref,lat,lng,imagePath,wifi,aircon,water,electric,bathroom,pets,visitors,cctv
        lines.add("L001,Jabien's Boarding House,kenneth@boardr.com,Carmen,Single Room,3500," +
            "Cozy single room in Carmen with great ventilation,Wi-Fi;Bed Included;Study Table;Laundry Area," +
            "Mixed,8.4542,124.6319,listings/jabiens.jpg,true,false,true,false,Shared CR,false,true,true");
        lines.add("L002,Moneva's Lodge,kenneth@boardr.com,Puntod,Bedspace,2500," +
            "Affordable bedspace near the city waterfront,Wi-Fi;Fan;Bed Included," +
            "Female Only,8.4891,124.6467,listings/monevas.jpg,true,false,true,false,Shared CR,false,false,false");
        lines.add("L003,Roble Transient Home,matoy@boardr.com,Lapasan,Studio,6500," +
            "Modern studio unit in Lapasan perfect for professionals,Wi-Fi;Aircon;Bed Included;Cabinet;Refrigerator," +
            "Mixed,8.4748,124.6522,listings/roble.jpg,true,true,true,true,Private CR,false,true,true");
        lines.add("L004,Gerong Apartment,matoy@boardr.com,Nazareth,Self-contained,5000," +
            "Self-contained unit in quiet Nazareth neighborhood,Wi-Fi;Fan;Bed Included;Cabinet;Study Table;Kitchen Access," +
            "Mixed,8.4612,124.6411,listings/gerong.jpg,true,false,true,false,Private CR,true,true,false");
        lines.add("L005,Estoque Boarding House,inday@boardr.com,Kauswagan,Bedspace,2800," +
            "Clean bedspace with security in Kauswagan near Liceo,Wi-Fi;Fan;Bed Included;Study Table," +
            "Male Only,8.4678,124.6598,listings/estoque.jpg,true,false,false,false,Shared CR,false,false,true");
        Files.write(Paths.get(LISTINGS_FILE), lines);
    }

    public static List<Listing> getAllListings() {
        List<Listing> listings = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(Paths.get(LISTINGS_FILE));
            for (String line : lines) {
                if (line.trim().isEmpty()) continue;
                Listing l = Listing.fromCSV(line);
                if (l != null) listings.add(l);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return listings;
    }

    public static List<Listing> getListingsByLandlord(String landlordEmail) {
        return getAllListings().stream()
            .filter(l -> l.getLandlordEmail().equalsIgnoreCase(landlordEmail))
            .collect(Collectors.toList());
    }

    public static void saveListing(Listing listing) {
        List<Listing> all = getAllListings();
        boolean found = false;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId().equals(listing.getId())) {
                all.set(i, listing);
                found = true;
                break;
            }
        }
        if (!found) all.add(listing);
        writeListings(all);
    }

    public static void deleteListing(String listingId) {
        List<Listing> all = getAllListings();
        all.removeIf(l -> l.getId().equals(listingId));
        writeListings(all);
    }

    private static void writeListings(List<Listing> listings) {
        try {
            List<String> lines = listings.stream().map(Listing::toCSV).collect(Collectors.toList());
            Files.write(Paths.get(LISTINGS_FILE), lines);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String generateListingId() {
        List<Listing> all = getAllListings();
        int max = all.stream().mapToInt(l -> {
            try { return Integer.parseInt(l.getId().replaceAll("[^0-9]", "")); }
            catch (Exception e) { return 0; }
        }).max().orElse(0);
        return "L" + String.format("%03d", max + 1);
    }

    // ========== MESSAGES ==========

    private static void seedMessages() throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("oni@boardr.com,kenneth@boardr.com,L001,Hi! Is the room still available?,2024-01-15 10:30");
        lines.add("kenneth@boardr.com,oni@boardr.com,L001,Yes it is! Come visit anytime.,2024-01-15 10:45");
        lines.add("khafoi@boardr.com,inday@boardr.com,L005,Magkano po ang deposit?,2024-01-16 09:00");
        lines.add("inday@boardr.com,khafoi@boardr.com,L005,One month deposit lang po.,2024-01-16 09:15");
        Files.write(Paths.get(MESSAGES_FILE), lines);
    }

    public static List<Message> getAllMessages() {
        List<Message> messages = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(Paths.get(MESSAGES_FILE));
            for (String line : lines) {
                if (line.trim().isEmpty()) continue;
                Message m = Message.fromCSV(line);
                if (m != null) messages.add(m);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return messages;
    }

    public static List<Message> getConversation(String email1, String email2, String listingId) {
        return getAllMessages().stream()
            .filter(m -> m.getListingId().equals(listingId) &&
                ((m.getSenderEmail().equals(email1) && m.getReceiverEmail().equals(email2)) ||
                 (m.getSenderEmail().equals(email2) && m.getReceiverEmail().equals(email1))))
            .collect(Collectors.toList());
    }

    public static List<Message> getMessagesForLandlord(String landlordEmail) {
        return getAllMessages().stream()
            .filter(m -> m.getSenderEmail().equals(landlordEmail) || m.getReceiverEmail().equals(landlordEmail))
            .collect(Collectors.toList());
    }

    public static List<Message> getMessagesForTenant(String tenantEmail) {
        return getAllMessages().stream()
            .filter(m -> m.getSenderEmail().equals(tenantEmail) || m.getReceiverEmail().equals(tenantEmail))
            .collect(Collectors.toList());
    }

    public static void sendMessage(Message message) {
        try {
            String line = message.toCSV();
            Files.write(Paths.get(MESSAGES_FILE), (line + System.lineSeparator()).getBytes(),
                StandardOpenOption.APPEND);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
}
