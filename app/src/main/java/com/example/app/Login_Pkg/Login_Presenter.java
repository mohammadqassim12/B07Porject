package com.example.app.Login_Pkg;

public class Login_Presenter {
    public String Username;
    private String Password;
    private int ErrorCode;
    private final Login_Model model;
    private final Login_View view;
    //Constructor
    public Login_Presenter(Login_Model model, Login_View view, String U_in, String P_in)
    {
        this.model = model;
        this.view = view;
        Username = U_in;
        Password = P_in;
    }
    //Waits for the database to answer before deciding which page to open
    public void logIn()
    {
        model.findPassword(Username, new Login_Model.Password_Listener() {
            @Override
            public void onPassword(String databasePassword) {
                if (ErrorExists(databasePassword)) {
                    view.showMessage(createMessage());
                }
                else if (checkAdmin()) {
                    view.openAdminHome();
                }
                else {
                    view.openStudentHome(Username);
                }
            }

            @Override
            public void onFailure() {
                view.showMessage("Could not reach the database, please try again");
            }
        });
    }
    //returns True if an error exists in the user input, false o/w
    public boolean ErrorExists(String s) {
        if (s == null) {
            ErrorCode = 1;
        }
        else if (s.equals(Password)) {
            ErrorCode = 0;
        }
        else {
            ErrorCode = 2;
        }
        return ErrorCode != 0;
    }

    //Checks if the user input of the initialized Username is an admin assuming admin userIDs start with a
    public boolean checkAdmin()
    {
        return Username.startsWith("a");
    }
    //Returns the string to be displayed to the user if an error has occurred with the initialized ErrorCode
    public String createMessage()
    {
        if (ErrorCode == 1)
        {
            return ("This User ID does not exist");
        }
            return ("The password is incorrect");
        //Only is returned if ErrorCode == 2
    }

}
