/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.session;

public class AppSession {

    public static String loggedInUsername = "";
    public static String loggedInAccountType = "";
    public static String loggedInStatus = "";

    public static void clearSession() {
        loggedInUsername = "";
        loggedInAccountType = "";
        loggedInStatus = "";
    }
}
