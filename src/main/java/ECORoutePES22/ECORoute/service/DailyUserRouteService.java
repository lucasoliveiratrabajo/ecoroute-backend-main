package ECORoutePES22.ECORoute.service;

import ECORoutePES22.ECORoute.model.User;
import ECORoutePES22.ECORoute.model.route.UserRouteDateInstance;
import ECORoutePES22.ECORoute.model.route.dto.OriDestRuta;
import ECORoutePES22.ECORoute.model.route.dto.UserDailyEcoValues;
import ECORoutePES22.ECORoute.repository.route.UserRouteDateRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class to group UserRouteDateInstance objects into DailyUserRoute objects.
 * This class handles the logic of aggregating data retrieved from the database.
 */
@Service
public class DailyUserRouteService {

    @Autowired
    private UserRouteDateRepository userRouteDateRepository;

    public UserDailyEcoValues getEstalviCO2Dia()
    {
        UserDailyEcoValues udev = new UserDailyEcoValues();
        LocalDate date = LocalDate.now();
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59, 999999999);
        List<UserRouteDateInstance> l = this.userRouteDateRepository.findByDateTimeBetweenOrderByDateTimeAsc(startOfDay, endOfDay);
        for (UserRouteDateInstance route :  l)
        {
            udev.addEstalvi(route.getRoute().getEstalviEmissionsRuta());
            udev.addDistancia(route.getRoute().getDistancia());
            udev.addTemps(route.getRoute().getTempsTotal());
        }
        udev.setNumRutes(l.toArray().length);
        return udev;
    }

    public List<UserRouteDateInstance> getEstalviCO2Total()
    {
        return this.userRouteDateRepository.findAllByOrderByDateTimeDesc();
    }

    public UserDailyEcoValues getEstalviCO2DiaUser(String userId)
    {
        UserDailyEcoValues udev = new UserDailyEcoValues();
        LocalDate date = LocalDate.now();
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59, 999999999);
        List<UserRouteDateInstance> l = this.userRouteDateRepository.findByUser_EmailAndDateTimeBetweenOrderByDateTimeAsc(userId, startOfDay, endOfDay);
        for (UserRouteDateInstance route :  l)
        {
            udev.addEstalvi(route.getRoute().getEstalviEmissionsRuta());
            udev.addDistancia(route.getRoute().getDistancia());
            udev.addTemps(route.getRoute().getTempsTotal());
        }
        udev.setNumRutes(l.toArray().length);
        return udev;
    }

    public List<UserRouteDateInstance> getEstalviCO2TotalUser(String userId)
    {
        return this.userRouteDateRepository.findByUser_EmailOrderByDateTimeAsc(userId);
    }

    @Transactional
    public void save(UserRouteDateInstance userRouteDateInstance)
    {
        userRouteDateRepository.save(userRouteDateInstance);
        userRouteDateInstance.getUser().addRouteTaken(userRouteDateInstance);
    }

    @Transactional
    public List<?> co2Userestalvi(String userId)
    {
        return userRouteDateRepository.findDailyCo2UsageByUserId(userId);
    }

    @Transactional
    public List<UserRouteDateInstance> co2UserInfo(String userId)
    {
        return userRouteDateRepository.findByUser_EmailOrderByDateTimeAsc(userId);
    }

    @Transactional
    public List<?> getRecentuserRoutes(String userId)
    {
        List<UserRouteDateInstance> top7routes = userRouteDateRepository.findTop7ByUser_EmailOrderByDateTimeDesc(userId);

        List<OriDestRuta> routesTaken = new ArrayList<>();
        for (UserRouteDateInstance top7route : top7routes) {
            routesTaken.add(new OriDestRuta(top7route.getRoute().getDesti(), top7route.getRoute().getInici()));
        }
        return routesTaken;
    }
}