package org.openmrs.module.authenticationui.page.controller.admin;

import org.junit.jupiter.api.Test;
import org.openmrs.Location;
import org.openmrs.api.LocationService;
import org.openmrs.module.authentication.UserLogin;

import java.util.Arrays;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ActiveUsersPageControllerTest {

	@Test
	public void shouldGetSessionLocationOfEachLoginThatHasOne() {
		Location clinic = new Location(1);
		Location ward = new Location(2);
		LocationService locationService = mock(LocationService.class);
		when(locationService.getLocation(1)).thenReturn(clinic);
		when(locationService.getLocation(2)).thenReturn(ward);

		UserLogin atClinic = login(1);
		UserLogin alsoAtClinic = login(1);
		UserLogin atWard = login(2);
		UserLogin noLocation = login(null);
		UserLogin unknownLocation = login(3);

		Map<String, Location> sessionLocations = new ActiveUsersPageController().getSessionLocations(
				Arrays.asList(atClinic, alsoAtClinic, atWard, noLocation, unknownLocation), locationService);

		assertEquals(3, sessionLocations.size());
		assertSame(clinic, sessionLocations.get(atClinic.getLoginId()));
		assertSame(clinic, sessionLocations.get(alsoAtClinic.getLoginId()));
		assertSame(ward, sessionLocations.get(atWard.getLoginId()));
		assertFalse(sessionLocations.containsKey(noLocation.getLoginId()));
		assertFalse(sessionLocations.containsKey(unknownLocation.getLoginId()));
		verify(locationService, times(1)).getLocation(1);
	}

	private UserLogin login(Integer sessionLocationId) {
		UserLogin login = new UserLogin();
		login.setSessionLocationId(sessionLocationId);
		return login;
	}
}
