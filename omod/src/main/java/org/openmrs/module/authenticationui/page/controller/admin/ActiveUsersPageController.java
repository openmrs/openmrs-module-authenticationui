package org.openmrs.module.authenticationui.page.controller.admin;

import org.openmrs.Location;
import org.openmrs.api.LocationService;
import org.openmrs.api.context.Context;
import org.openmrs.module.authentication.UserLogin;
import org.openmrs.module.authentication.UserLoginTracker;
import org.openmrs.module.authenticationui.AuthenticationUiConfig;
import org.openmrs.ui.framework.UiUtils;
import org.openmrs.ui.framework.annotation.SpringBean;
import org.openmrs.ui.framework.page.PageModel;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Administrative page to view currently logged-in users
 */
public class ActiveUsersPageController {

    public String get(PageModel model, UiUtils ui,
                      @SpringBean("authenticationUiConfig") AuthenticationUiConfig authenticationUiConfig,
                      @SpringBean("locationService") LocationService locationService) {
        if (!Context.hasPrivilege(authenticationUiConfig.getAccountAdminPrivilege())) {
            return "redirect:" + authenticationUiConfig.getHomePageUrl(ui);
        }
        List<UserLogin> activeUsers = new ArrayList<>(UserLoginTracker.getActiveLogins().values());
        model.addAttribute("authenticationUiConfig", authenticationUiConfig);
        model.addAttribute("activeUsers", activeUsers);
        model.addAttribute("sessionLocations", getSessionLocations(activeUsers, locationService));
        return "admin/activeUsers";
    }

    /**
     * @return the session location of each of the given logins that has one, keyed on login id
     */
    protected Map<String, Location> getSessionLocations(Collection<UserLogin> logins, LocationService locationService) {
        Map<Integer, Location> locationsById = new HashMap<>();
        Map<String, Location> sessionLocations = new HashMap<>();
        for (UserLogin login : logins) {
            Integer locationId = login.getSessionLocationId();
            if (locationId != null) {
                Location location = locationsById.computeIfAbsent(locationId, locationService::getLocation);
                if (location != null) {
                    sessionLocations.put(login.getLoginId(), location);
                }
            }
        }
        return sessionLocations;
    }
}
