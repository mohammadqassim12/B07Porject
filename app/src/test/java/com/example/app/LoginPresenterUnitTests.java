package com.example.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import com.example.app.Login_Pkg.Login_Model;
import com.example.app.Login_Pkg.Login_Presenter;
import com.example.app.Login_Pkg.Login_View;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class LoginPresenterUnitTests {
    @Mock
    private Login_Model model;
    @Mock
    private Login_View view;
    @Captor
    private ArgumentCaptor<Login_Model.Password_Listener> listener;

    private Login_Presenter createPresenter(String username, String password) {
        return new Login_Presenter(model, view, username, password);
    }

    private Login_Model.Password_Listener startLogin(String username, String password) {
        createPresenter(username, password).logIn();
        verify(model).findPassword(eq(username), listener.capture());
        return listener.getValue();
    }

    @Test
    public void usernameStartingWithAIsAdmin() {
        assertTrue(createPresenter("a1001", "secret").checkAdmin());
    }

    @Test
    public void usernameWithALaterIsNotAdmin() {
        assertFalse(createPresenter("sa1001", "secret").checkAdmin());
    }

    @Test
    public void matchingPasswordHasNoError() {
        assertFalse(createPresenter("s1001", "secret").ErrorExists("secret"));
    }

    @Test
    public void missingUserHasError() {
        Login_Presenter presenter = createPresenter("s1001", "secret");
        assertTrue(presenter.ErrorExists(null));
        assertEquals("This User ID does not exist", presenter.createMessage());
    }

    @Test
    public void wrongPasswordHasError() {
        Login_Presenter presenter = createPresenter("s1001", "secret");
        assertTrue(presenter.ErrorExists("different"));
        assertEquals("The password is incorrect", presenter.createMessage());
    }

    @Test
    public void nothingHappensBeforeTheDatabaseAnswers() {
        startLogin("s1001", "secret");
        verifyNoInteractions(view);
    }

    @Test
    public void studentLogsInOnTheFirstTry() {
        startLogin("s1001", "secret").onPassword("secret");
        verify(view).openStudentHome("s1001");
        verifyNoMoreInteractions(view);
    }

    @Test
    public void adminLogsInOnTheFirstTry() {
        startLogin("a1001", "secret").onPassword("secret");
        verify(view).openAdminHome();
        verifyNoMoreInteractions(view);
    }

    @Test
    public void wrongPasswordOnlyShowsAMessage() {
        startLogin("a1001", "secret").onPassword("different");
        verify(view).showMessage("The password is incorrect");
        verifyNoMoreInteractions(view);
    }

    @Test
    public void databaseFailureOnlyShowsAMessage() {
        startLogin("s1001", "secret").onFailure();
        verify(view).showMessage("Could not reach the database, please try again");
        verifyNoMoreInteractions(view);
    }
}
