package com.example.app.Login_Pkg;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseException;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.concurrent.TimeUnit;

public class Login_Model {
    private static final int TIMEOUT_SECONDS = 10;

    public interface Password_Listener {
        void onPassword(String password);
        void onFailure();
    }

    public DatabaseReference DB_ref;

    public Login_Model()
    {
        DB_ref = FirebaseDatabase.getInstance().getReference("User Database");
    }

    //Gives null to the listener when the user does not exist
    public void findPassword(String Username, Password_Listener listener) {
        DatabaseReference pass_key;
        try {
            pass_key = DB_ref.child(Username).child("password");
        } catch (DatabaseException e) {
            //Firebase does not allow characters like '.' in a key, so no user can have this ID
            listener.onPassword(null);
            return;
        }
        Task<DataSnapshot> answer = Tasks.withTimeout(pass_key.get(), TIMEOUT_SECONDS, TimeUnit.SECONDS);
        answer.addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Object password = task.getResult().getValue();
                listener.onPassword(password == null ? null : password.toString());
            }
            else {
                listener.onFailure();
            }
        });
    }
}
