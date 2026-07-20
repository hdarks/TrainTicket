package org.example.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.entities.Ticket;
import org.example.enums.BookingStatus;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class TicketRepository {
    private static final String TICKETS_PATH = "app/src/main/java/org/example/localDb/tickets.json";
    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<Ticket> loadTickets() throws IOException {
        File file = new File(TICKETS_PATH);
        if (!file.exists()) {
            file.createNewFile();
            objectMapper.writeValue(file, new ArrayList<Ticket>());
        }
        if (file.length() == 0) { return new ArrayList<>(); }
        return objectMapper.readValue(file, new TypeReference<List<Ticket>>() {});
    }
    public void saveTickets(List<Ticket> tickets) throws IOException {
        objectMapper.writeValue(new File(TICKETS_PATH), tickets);
    }

    public void saveTicket(Ticket ticket) throws IOException {
        List<Ticket> tickets = loadTickets();
        tickets.add(ticket);
        saveTickets(tickets);
    }
    public void updateTicket(Ticket updatedTicket) throws IOException {
        List<Ticket> tickets = loadTickets();
        for (int i=0; i<tickets.size(); i++) {
            if (tickets.get(i).getTicketId().equals(updatedTicket.getTicketId())) {
                tickets.set(i, updatedTicket);
                break;
            }
        }
        saveTickets(tickets);
    }
}