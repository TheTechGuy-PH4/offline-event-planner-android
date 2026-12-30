package com.motherland.eventplanner;

import static org.junit.Assert.*;

import org.junit.Test;

public class PasswordHasherTest {
  @Test
  public void independentSaltsAndRoundTrip() {
    String password = "Local fixture password 2031!",
        first = PasswordHasher.hash(password),
        second = PasswordHasher.hash(password);
    assertNotEquals(first, second);
    assertFalse(first.contains(password));
    assertTrue(PasswordHasher.verify(password, first));
    assertFalse(PasswordHasher.verify("Wrong fixture password", first));
  }

  @Test
  public void absentOrMalformedStoredValuesDoNotAuthenticate() {
    for (String stored :
        new String[] {
          null, "", "plaintext", "other$600000$abc$abc", "pbkdf2-sha256$600000$bad$bad"
        }) assertFalse(PasswordHasher.verify("Local fixture password 2031!", stored));
    assertFalse(PasswordHasher.verify(null, "invalid"));
  }
}
