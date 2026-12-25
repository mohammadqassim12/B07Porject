package com.example.app.Login_Pkg;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.app.R;
import com.example.app.admin_home;
import com.example.app.signup;
import com.example.app.student_homepage;
import com.google.android.material.snackbar.Snackbar;

public class login extends AppCompatActivity implements Login_View {
    EditText UserName_in;
    EditText Password_in;

    private TextView login_click;
    private TextView signup_click;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getSupportActionBar().hide();
        setContentView(R.layout.login_screen);
        login_click = (TextView) findViewById(R.id.log_in);
        login_click.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UserName_in = (EditText) findViewById(R.id.username);
                Password_in = (EditText) findViewById(R.id.password);
                String Username = UserName_in.getText().toString();
                String Password = Password_in.getText().toString();
                login_click.setEnabled(false);
                new Login_Presenter(new Login_Model(), login.this, Username, Password).logIn();
            }
        });
                signup_click = (TextView) findViewById(R.id.sign_up);
                signup_click.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        startActivity(new Intent(login.this, signup.class));
                    }
                });
    }

    @Override
    public void openAdminHome() {
        login_click.setEnabled(true);
        startActivity(new Intent(login.this, admin_home.class));
    }

    @Override
    public void openStudentHome(String studentID) {
        login_click.setEnabled(true);
        Intent intent = new Intent(login.this, student_homepage.class);
        intent.putExtra("studentID", studentID);
        startActivity(intent);
    }

    @Override
    public void showMessage(String message) {
        login_click.setEnabled(true);
        Snackbar.make(login_click, message, 2000).show();
    }
}
