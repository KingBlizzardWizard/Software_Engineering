import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PostManager {
    private static final String DB_URL = "jdbc:sqlite:userdata.db"; 
    public static String query; 
    
    public static void main(String[] args) {
        PostManager f = new PostManager();
        // f.sendFriendRequest("Owen", "Joao");
        // f.acceptFriendRequest("Joao", "Owen");
        //String s = f.getStatus("Joao", "Owen");
        f.makePost("Roland, ANGELA!!!", 1);
        // System.out.print(s);
    }

    


        //this cant check for duplicate friends, might be easier
        //to implement in the main method with some other checks

        // takes in a user1 and user2, which are the names in the table
        //adds a connection from user1 to user2 in friends with status PENDING
        //also adds a connection from user2 to user1 with status PENDING
    public static void makePost(String Text, int postValue){
        // adds a connection between user1 and user2 with status PENDING
        try (var con = DriverManager.getConnection(DB_URL)){
            System.out.println("Connected to post database, preparing query");
            query =  "INSERT INTO posts (User, Post1,Post2,Post3) VALUES (?,?,?, ?)";
            try (PreparedStatement stmt =
                    con.prepareStatement(query)) {
                        stmt.setString(postValue+1, Text);
                        // not sure if this needs to be a ? or can just be PENDING, but doing
                        // it anyways to be safe
                        stmt.executeUpdate();
                    } catch (SQLException e){System.out.println(e.getMessage());}
            } catch(SQLException e){System.out.println(e.getMessage());}
    }



    // changes the status between user1 to user2 and user2 to user1 to ACCEPTED
    // denying should possibly be handled in the main method, 
    // might need a new method here to handle deleting the PENDING status from
    // the database however

    // potential privacy option needed to block a user from sending friend requests.
    //There is alwasys duplicates

    // public static void acceptFriendRequest(String user1, String user2){
    //     query = "UPDATE friends SET status = ? WHERE user1 = ? AND user2 = ?";
    //     try (var con = DriverManager.getConnection(DB_URL)){
    //         try(PreparedStatement stmt = con.prepareStatement(query)){
    //             stmt.setString(1,"ACCEPTED");
    //             // sets user1 to user2 status as ACCEPTED
    //             stmt.setString(2,user1);
    //             stmt.setString(3,user2);
    //             stmt.executeUpdate();
    //             // sets user2 to user1 status as ACCEPTED
    //             stmt.setString(2,user2);
    //             stmt.setString(3,user1);
    //             stmt.executeUpdate();
    //             } catch (SQLException e){System.out.println(e.getMessage());}
    //     } catch(SQLException e){System.out.println(e.getMessage());}
    // }


    public String getPosts(String user1, String User2){
        query = "SELECT status FROM friends WHERE user1= '" + user1 + "' AND user2= '" + User2 +"'";
        System.out.println(query);
        try (var con = DriverManager.getConnection(DB_URL)){
            var stmt = con.createStatement(); 
            var rs = stmt.executeQuery(query);
            String s = rs.getString("status");
            return s; 
        } catch (SQLException e){System.out.println(e.getMessage());
            return "Error";
        }         
    }
}
