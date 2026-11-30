import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.SQLException;
import java.util.ArrayList;
public class TicketRepositoryTest {

private TicketRepository repository;
private String password;
private ArrayList<Integer> createdTicketIds;

@BeforeEach 
void setUp(){
    repository = new TicketRepository("jdbc:postgresql://localhost:5432/techsupporttracker_test");
    password = System.getenv("DB_PASSWORD");
    createdTicketIds = new ArrayList<>();
}

@AfterEach 
void tearDown() throws SQLException{

    SQLException cleanupException = null;
    for(int id : createdTicketIds){
        try{
            repository.deleteTicket(id, password);
        }catch(SQLException e){
            if(cleanupException == null){
                cleanupException = e;
            }else{
                cleanupException.addSuppressed(e);
            }
        }
    
    }

    if(cleanupException != null){
        throw cleanupException;
    }
}
// Test 14:
@Test 
void findTicketByIdReturnsNullWhenTicketDoesNotExist() throws SQLException{
    
    int id = -1;

    Ticket ticket = repository.findTicketById(id, password);
    // Checking if the ticket is null
    assertNull(ticket);

}

// Test 15:
@Test 
void findTicketByIdReturnsTicketWhenIdExists()throws SQLException{
    
    int id = repository.addTicket("Find Ticket By ID Test","Testing ticket retrieval by ID", password);
    createdTicketIds.add(id);
    Ticket ticket = repository.findTicketById(id, password);
    assertNotNull(ticket);
    assertEquals("Find Ticket By ID Test", ticket.getTitle());
    assertEquals(id,ticket.getId());
}
// Test 16:
@Test 
void deleteTicketRemovesTicketFromDatabase() throws SQLException{
    
    int id = repository.addTicket("Ticket Delete Test","Ticket for testing delete method",password);
    assertTrue(id > 0);
    createdTicketIds.add(id);
    boolean deleted = repository.deleteTicket(id, password);
    assertTrue(deleted);
    Ticket ticket = repository.findTicketById(id, password);
    assertNull(ticket);
}
 

// Test 17:
@Test 
void updateTicketStatusChangesStatusInDatabase() throws SQLException{
    
    int id = repository.addTicket("Update status ticket", "Testing status ticket update", password);
    assertTrue(id>0);
    createdTicketIds.add(id);
    boolean ticketUpdated = repository.updateTicketStatus(id,"In Progress", password);
    assertTrue(ticketUpdated);
    Ticket ticket = repository.findTicketById(id, password);
    assertNotNull(ticket);
    assertEquals("In Progress",ticket.getStatus());

}

// Test 18:
@Test 
void updateTicketStatusReturnsFalseWhenTicketDoesNotExist() throws SQLException{
    
    int id = -1;
    boolean statusUpdated = repository.updateTicketStatus(id, "Closed", password);
    assertFalse(statusUpdated);
}

// Test 19:
@Test
void deleteTicketReturnsFalseWhenTicketDoesNotExist() throws SQLException{
   
    int id = -1;
    boolean deleted = repository.deleteTicket(id, password);
    assertFalse(deleted);
}

// Test 20:
@Test
void searchTicketsByTitleFindsMatchingTicket() throws SQLException{
   
    int id = repository.addTicket("Search Ticket Title Test", "Testing search tickets by title", password);
    assertTrue(id > 0);
    createdTicketIds.add(id);
    ArrayList <Ticket> tickets = repository.searchTicketsByTitle("Search Ticket Title", password);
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
    

}

// Test 21:
@Test 
void searchTicketsByTitleReturnsEmptyListWhenNoMatch() throws SQLException{
    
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
   
    int id = repository.addTicket("Search Status Test","Testing search tickets by status", password);
    assertTrue(id>0);
    createdTicketIds.add(id);
    boolean statusUpdate = repository.updateTicketStatus(id, "In Progress", password);
    assertTrue(statusUpdate);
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
}



// Test 23:
@Test
void searchTicketsByStatusReturnsEmptyListWhenNoMatch() throws SQLException{

    ArrayList <Ticket> tickets = repository.searchTicketsByStatus("Nonexistent Status", password);
    assertNotNull(tickets);
    assertTrue(tickets.isEmpty());

}

// Test 24:
@Test
void addTicketCreatesTicketWithCorrectDetails() throws SQLException{


    int id = repository.addTicket("Add Ticket Test", "Testing ticket creation", password);
    assertTrue(id>0);
    createdTicketIds.add(id);

    Ticket ticket = repository.findTicketById(id, password);
    assertNotNull(ticket);
    assertEquals(id,ticket.getId());
    assertEquals("Add Ticket Test",ticket.getTitle());
    assertEquals("Testing ticket creation", ticket.getDescription());
    assertEquals("Open",ticket.getStatus());


}

// Test 25:
@Test 
void viewAllTicketsReturnsCreatedTickets() throws SQLException{
    

    int id1 = repository.addTicket("View All Ticket One", "Testing first ticket", password);
    assertTrue(id1> 0);
    createdTicketIds.add(id1);
    int id2 = repository.addTicket("View All Ticket Two", "Testing second ticket", password);
    assertTrue(id2>0);
    createdTicketIds.add(id2);
    ArrayList <Ticket> tickets = repository.viewAllTickets(password);
    assertNotNull(tickets);
    assertFalse(tickets.isEmpty());
    boolean found1 = false;
    boolean found2 = false;

    for(Ticket currentTicket : tickets){
        if(currentTicket.getId() == id1){
            found1 = true;
        }else if(currentTicket.getId() == id2){
            found2 = true;
        }
        if(found1 && found2){
            break;
        }
    }

    assertTrue(found1);
    assertTrue(found2);

}

// Test 26:
@Test 
void countAllTicketsIncreasesAfterAddingTicket() throws SQLException{
    
    int countBefore = repository.countAllTickets(password);
    int id = repository.addTicket("Count All Tickets Test", "Testing total ticket count", password);
    assertTrue(id>0);
    createdTicketIds.add(id);
    int countAfter = repository.countAllTickets(password);
    assertEquals(countBefore + 1, countAfter);
    
}

// Test 27:
@Test 
void countTicketsByStatusIncreasesAfterAddingMatchingTicket() throws SQLException{
    
    int countBefore = repository.countTicketsByStatus("In Progress", password);
    int id = repository.addTicket("Count Tickets By Status Test", "Testing ticket count by status", password);
    assertTrue(id>0);
    createdTicketIds.add(id);
    boolean updated = repository.updateTicketStatus(id,"In Progress", password);
    assertTrue(updated);
    int countAfter = repository.countTicketsByStatus("In Progress",password);
    assertEquals(countBefore + 1, countAfter);
   
    
}
}