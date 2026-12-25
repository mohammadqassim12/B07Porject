package com.example.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.app.Login_Pkg.Login_Presenter;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class LoginPresenterUnitTests {
    @Mock
    private Context context;
    @Mock
    private SharedPreferences preferences;
    @Mock
    private SharedPreferences.Editor editor;

    @Before
    public void setUp() {
        when(context.getSharedPreferences("myPreferences", Context.MODE_PRIVATE)).thenReturn(preferences);
        when(preferences.edit()).thenReturn(editor);
    }

    private Login_Presenter createPresenter(String username, String password) {
        return new Login_Presenter(context, username, password);
    }

    @Test
    public void constructorSetsUsernameAndPreferences() {
        Login_Presenter presenter = createPresenter("s1001", "secret");
        assertEquals("s1001", presenter.Username);
        assertEquals(preferences, presenter.pref);
        assertEquals(editor, presenter.edit);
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
}
