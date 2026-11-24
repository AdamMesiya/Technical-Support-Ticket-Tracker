import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.SQLException;
import java.util.ArrayList;
public class TicketRepositoryTest {
// Test 14:
@Test 
void findTicketByIdReturnsNullWhenTicketDoesNotExist() throws SQLException{
    TicketRepository repository = new TicketRepository();
    String password = System.getenv( "DB_PASSWORD");
    int id = 20;

    Ticket ticket = repository.findTicketById(id, password);
    // Checking if the ticket is null
    assertNull(ticket);

}

// Test 15:
@Test 
void findTicketByIdReturnsTicketWhenIdExists()throws SQLException{
    TicketRepository repository = new TicketRepository();
    String password = System.getenv("DB_PASSWORD");
    int id = repository.addTicket("Find Ticket By ID Test","Testing ticket retrieval by ID", password);
try{

    Ticket ticket = repository.findTicketById(id, password);
    assertNotNull(ticket);
    assertEquals("Find Ticket By ID Test", ticket.getTitle());
    assertEquals(id,ticket.getId());
}finally{
    boolean deleteTicket = repository.deleteTicket(id, password);
    assertTrue(deleteTicket);
}
}
// Test 16:
@Test 
void deleteTicketRemovesTicketFromDatabase() throws SQLException{
    TicketRepository repository = new TicketRepository();
    String password = System.getenv("DB_PASSWORD");
    int id = repository.addTicket("Ticket Delete Test","Ticket for testing delete method",password);
    try{
        boolean deleteTicket = repository.deleteTicket(id,password);
        assertTrue(deleteTicket);
        Ticket ticket = repository.findTicketById(id, password);
        assertNull(ticket);
    }finally{
        if(repository.findTicketById(id, password) != null){
            boolean deleted = repository.deleteTicket(id,password);
            assertTrue(deleted);

        }
    }
}
 

// Test 17:
@Test 
void updateTicketStatusChangesStatusInDatabase() throws SQLException{
    TicketRepository repository = new TicketRepository();
    String password = System.getenv("DB_PASSWORD");
    int id = repository.addTicket("Update status ticket", "Testing status ticket update", password);
    try{
        // Updates ticket status for testing status update
        boolean ticketUpdated = repository.updateTicketStatus(id, "In Progress", password);
        // Checks if the status was updated using a boolean
        assertTrue(ticketUpdated);
        Ticket ticket = repository.findTicketById(id, password);
        // Checks if PostgreSQL returned a ticket
        assertNotNull(ticket);
        // Checks if the tickets status matches the expected status
        assertEquals("In Progress", ticket.getStatus());

    }finally{
        // Deletes the ticket used for testing status update
        boolean deleted = repository.deleteTicket(id,password);
        // Checks if that ticket was deleted using a boolean
        assertTrue(deleted);
    }
}

// Test 18:
@Test 
void UpdateTicketStatusReturnsFalseWhenTicketDoesNotExist() throws SQLException{
    TicketRepository repository = new TicketRepository();
    String password = System.getenv("DB_PASSWORD");
    int id = -1;
    boolean statusUpdated = repository.updateTicketStatus(id, "Closed", password);
    assertFalse(statusUpdated);
}

// Test 19:
@Test
void deleteTicketReturnsFalseWhenTicketDoesNotExist() throws SQLException{
    TicketRepository repository = new TicketRepository();
    String password = System.getenv("DB_PASSWORD");
    int id = -1;
    boolean deleted = repository.deleteTicket(id, password);
    assertFalse(deleted);
}

// Test 20:
@Test
void searchTicketsByTitleFindsMatchingTicket() throws SQLException{
    TicketRepository repository = new TicketRepository();
    String password = System.getenv("DB_PASSWORD");
    int id = repository.addTicket("Search Ticket Title Test", "Testing search tickets by title", password);

    try{
    ArrayList <Ticket> tickets = repository.searchTicketsByTitle("Search Ticket Title Test",password);
    assertNotNull(tickets);
    assertFalse(tickets.isEmpty());
    boolean found = false;
    for(Ticket currentTicket : tickets){
        if(currentTicket.getId() == id){
            found = true;
            break;
        }
    }
    assertTrue(found);
    } finally{
        repository.deleteTicket(id,password);
    }

}

// Test 21:
@Test 
void searchTicketsByTitleReturnsEmptyListWhenNoMatch() throws SQLException{
    TicketRepository repository = new TicketRepository();
    String password = System.getenv("DB_PASSWORD");
    // Checks for tickets matching the keyword and stores them in the tickets array
    ArrayList <Ticket> tickets = repository.searchTicketsByTitle("ABCD123",password);
    // Checks if a list object was returned
    assertNotNull(tickets);
    // Checks if the list is empty
    assertTrue(tickets.isEmpty());
}

// Test 22:
@Test 
void searchTicketsByStatusFindsMatchingTicket() throws SQLException{
    TicketRepository repository = new TicketRepository();
    String password = System.getenv("DB_PASSWORD");
    int id = repository.addTicket("Search Status Test","Testing search tickets by status", password);

    try{
        boolean updated = repository.updateTicketStatus(id, "In Progress", password);
        assertTrue(updated);
        ArrayList <Ticket> tickets = repository.searchTicketsByStatus("In Progress", password);
        assertNotNull(tickets);
        assertFalse(tickets.isEmpty());
        boolean found = false;
        for(Ticket currentTicket : tickets){
            if(currentTicket.getId() == id){
                found = true;
                break;
            }
        }
        assertTrue(found);

    } finally{
        repository.deleteTicket(id,password);
    }
}



// Test 23:
@Test
void searchTicketsByStatusReturnsEmptyListWhenNoMatch() throws SQLException{
    TicketRepository repository = new TicketRepository();
    String password = System.getenv("DB_PASSWORD");

    ArrayList <Ticket> tickets = repository.searchTicketsByStatus("Nonexistent Status", password);
    assertNotNull(tickets);
    assertTrue(tickets.isEmpty());

}
// Checks if ID is greater than 0
// Returns the ticket that is found using the ticket's ID

// Test 24:
@Test
void addTicketCreatesTicketWithCorrectDetails() throws SQLException{
    TicketRepository repository = new TicketRepository();
    String password = System.getenv("DB_PASSWORD");

    int id = repository.addTicket("Add Ticket Test", "Testing ticket creation", password);

    try{
        assertTrue(id > 0);
        Ticket ticket = repository.findTicketById(id, password);
        assertNotNull(ticket);
        assertEquals(id,ticket.getId());
        assertEquals("Add Ticket Test", ticket.getTitle());
        assertEquals("Testing ticket creation", ticket.getDescription());
        assertEquals("Open", ticket.getStatus());
        

    } finally{
        repository.deleteTicket(id, password);
    }
}

// Test 25:
@Test 
void viewAllTicketsReturnsCreatedTickets() throws SQLException{
    TicketRepository repository = new TicketRepository();
    String password = System.getenv("DB_PASSWORD");

    int id1 = repository.addTicket("View All Ticket One", "Testing first ticket", password);

    try{
        int id2 = repository.addTicket("View All Ticket Two", "Testing second ticket", password);

        try{
            ArrayList <Ticket> tickets = repository.viewAllTickets(password);
            assertNotNull(tickets);
            assertFalse(tickets.isEmpty());
            boolean found1 = false;
            boolean found2 = false;

            for(Ticket currentTicket : tickets){
                if(currentTicket.getId() == id1){
                    found1 = true;
                } else if(currentTicket.getId() == id2){
                    found2 = true;
                }
                
                if(found1 && found2){
                    break;
                }
            }

            assertTrue(found1);
            assertTrue(found2);
        }finally{
            repository.deleteTicket(id2,password);
        }
    } finally{
        repository.deleteTicket(id1,password);
    }

}

// Test 26:
@Test 
void countAllTicketsIncreasesAfterAddingTicket() throws SQLException{
    TicketRepository repository = new TicketRepository();
    String password = System.getenv("DB_PASSWORD");
    int countBefore = repository.countAllTickets(password);
    int id = repository.addTicket("Count All Tickets Test", "Testing total ticket count", password);
    try{
        int countAfter = repository.countAllTickets(password);
        assertEquals(countBefore + 1,countAfter);
    } finally{
        repository.deleteTicket(id,password);
    }
}

// Test 27:
@Test 
void countTicketsByStatusIncreasesAfterAddingMatchingTicket() throws SQLException{
    TicketRepository repository = new TicketRepository();
    String password = System.getenv("DB_PASSWORD");
    int countBefore = repository.countTicketsByStatus("In Progress", password);
    int id = repository.addTicket("Count Tickets By Status Test", "Testing ticket count by status", password);
    try{
        boolean updated = repository.updateTicketStatus(id,"In Progress", password);
        assertTrue(updated);
        int countAfter = repository.countTicketsByStatus("In Progress",password);
        assertEquals(countBefore + 1, countAfter);
    }finally{
        repository.deleteTicket(id,password);
    }

}
}
