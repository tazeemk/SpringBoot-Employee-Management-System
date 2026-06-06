package com.dtc.cwms.config;

import com.dtc.cwms.entity.AppUser;
import com.dtc.cwms.entity.Site;
import com.dtc.cwms.entity.Worker;
import com.dtc.cwms.repository.AppUserRepository;
import com.dtc.cwms.repository.SiteRepository;
import com.dtc.cwms.repository.WorkerRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LogManager.getLogger(DataSeeder.class);

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private WorkerRepository workerRepository;

    @Autowired
    private SiteRepository siteRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedUsers();
        seedSites();
        seedWorkers();
    }

    private void seedUsers() {
        if (userRepository.count() > 0) return;
        log.info("[Seeder] Creating default users...");

        AppUser admin = new AppUser();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole("ROLE_ADMIN");
        admin.setEnabled(true);
        userRepository.save(admin);

        AppUser supervisor = new AppUser();
        supervisor.setUsername("supervisor");
        supervisor.setPassword(passwordEncoder.encode("super123"));
        supervisor.setRole("ROLE_SUPERVISOR");
        supervisor.setEnabled(true);
        userRepository.save(supervisor);

        AppUser hr = new AppUser();
        hr.setUsername("hr");
        hr.setPassword(passwordEncoder.encode("hr123"));
        hr.setRole("ROLE_HR");
        hr.setEnabled(true);
        userRepository.save(hr);

        AppUser payroll = new AppUser();
        payroll.setUsername("payroll");
        payroll.setPassword(passwordEncoder.encode("payroll123"));
        payroll.setRole("ROLE_PAYROLL");
        payroll.setEnabled(true);
        userRepository.save(payroll);

        log.info("[Seeder] Users seeded: admin / supervisor / hr / payroll");
    }

    private void seedSites() {
        if (siteRepository.count() > 0) return;
        log.info("[Seeder] Creating sample sites...");

        Site s1 = new Site();
        s1.setSiteName("Hiranandani Heights");
        s1.setLocation("Powai, Mumbai");
        s1.setActive(true);
        siteRepository.save(s1);

        Site s2 = new Site();
        s2.setSiteName("DTC Towers Phase 2");
        s2.setLocation("Andheri East, Mumbai");
        s2.setActive(true);
        siteRepository.save(s2);

        Site s3 = new Site();
        s3.setSiteName("Green Valley Residences");
        s3.setLocation("Thane West");
        s3.setActive(true);
        siteRepository.save(s3);

        Site s4 = new Site();
        s4.setSiteName("Metro Rail Extension");
        s4.setLocation("Kurla, Mumbai");
        s4.setActive(false);
        siteRepository.save(s4);

        log.info("[Seeder] Sites seeded.");
    }

    private void seedWorkers() {
        if (workerRepository.count() > 0) return;
        log.info("[Seeder] Creating sample workers...");

        workerRepository.save(createWorker("Ramesh Kumar", "9876543210", "Mason", "650.00", true));
        workerRepository.save(createWorker("Suresh Patel", "9876543211", "Electrician", "800.00", true));
        workerRepository.save(createWorker("Mohan Das", "9876543212", "Plumber", "750.00", true));
        workerRepository.save(createWorker("Ajay Singh", "9876543213", "Helper", "500.00", true));
        workerRepository.save(createWorker("Vikram Rao", "9876543214", "Supervisor", "1200.00", true));
        workerRepository.save(createWorker("Deepak Sharma", "9876543215", "Mason", "620.00", true));
        workerRepository.save(createWorker("Ravi Yadav", "9876543216", "Helper", "480.00", false));

        log.info("[Seeder] Workers seeded.");
    }

    private Worker createWorker(String name, String phone, String designation, String rate, boolean active) {
        Worker w = new Worker();
        w.setName(name);
        w.setPhone(phone);
        w.setDesignation(designation);
        w.setDailyWageRate(new BigDecimal(rate));
        w.setActive(active);
        return w;
    }
}
