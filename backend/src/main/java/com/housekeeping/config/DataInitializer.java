package com.housekeeping.config;

import com.housekeeping.entity.ServiceItem;
import com.housekeeping.entity.ServiceWorker;
import com.housekeeping.entity.TimeSlot;
import com.housekeeping.enums.ServiceArea;
import com.housekeeping.enums.SkillType;
import com.housekeeping.repository.ServiceItemRepository;
import com.housekeeping.repository.ServiceWorkerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ServiceItemRepository serviceItemRepository;
    private final ServiceWorkerRepository serviceWorkerRepository;

    @Override
    public void run(String... args) {
        if (serviceItemRepository.findAll().isEmpty()) {
            initializeServiceItems();
        }
        if (serviceWorkerRepository.findAll().isEmpty()) {
            initializeServiceWorkers();
        }
        log.info("基础数据初始化完成");
    }

    private void initializeServiceItems() {
        log.info("初始化服务项目数据...");

        serviceItemRepository.save(ServiceItem.builder()
                .name("家庭日常保洁")
                .description("日常家庭保洁服务，包括地面清洁、家具擦拭、卫生间清洁等")
                .basePrice(new BigDecimal("150.00"))
                .durationMinutes(120)
                .requiredSkills(Arrays.asList(SkillType.HOUSE_CLEANING))
                .enabled(true)
                .build());

        serviceItemRepository.save(ServiceItem.builder()
                .name("深度保洁")
                .description("深度保洁服务，包括厨房深度清洁、卫生间深度清洁、窗户清洁等")
                .basePrice(new BigDecimal("300.00"))
                .durationMinutes(240)
                .requiredSkills(Arrays.asList(SkillType.DEEP_CLEANING, SkillType.KITCHEN_CLEANING, SkillType.BATHROOM_CLEANING))
                .enabled(true)
                .build());

        serviceItemRepository.save(ServiceItem.builder()
                .name("擦玻璃服务")
                .description("专业擦玻璃服务，包括室内外玻璃清洁")
                .basePrice(new BigDecimal("200.00"))
                .durationMinutes(90)
                .requiredSkills(Arrays.asList(SkillType.WINDOW_CLEANING))
                .enabled(true)
                .build());

        serviceItemRepository.save(ServiceItem.builder()
                .name("厨房专项清洁")
                .description("厨房专项清洁服务，包括油烟机、灶台、橱柜清洁等")
                .basePrice(new BigDecimal("180.00"))
                .durationMinutes(120)
                .requiredSkills(Arrays.asList(SkillType.KITCHEN_CLEANING))
                .enabled(true)
                .build());

        serviceItemRepository.save(ServiceItem.builder()
                .name("卫生间专项清洁")
                .description("卫生间专项清洁服务，包括马桶、浴缸、淋浴房清洁等")
                .basePrice(new BigDecimal("120.00"))
                .durationMinutes(60)
                .requiredSkills(Arrays.asList(SkillType.BATHROOM_CLEANING))
                .enabled(true)
                .build());

        serviceItemRepository.save(ServiceItem.builder()
                .name("洗衣服务")
                .description("上门洗衣服务，包括衣物分类清洗、烘干、熨烫")
                .basePrice(new BigDecimal("80.00"))
                .durationMinutes(60)
                .requiredSkills(Arrays.asList(SkillType.LAUNDRY))
                .enabled(true)
                .build());

        serviceItemRepository.save(ServiceItem.builder()
                .name("做饭服务")
                .description("上门做饭服务，根据需求准备午餐或晚餐")
                .basePrice(new BigDecimal("150.00"))
                .durationMinutes(120)
                .requiredSkills(Arrays.asList(SkillType.COOKING))
                .enabled(true)
                .build());

        serviceItemRepository.save(ServiceItem.builder()
                .name("育儿陪护")
                .description("专业育儿陪护服务，包括婴幼儿照护、早教互动等")
                .basePrice(new BigDecimal("200.00"))
                .durationMinutes(240)
                .requiredSkills(Arrays.asList(SkillType.CHILD_CARE))
                .enabled(true)
                .build());

        serviceItemRepository.save(ServiceItem.builder()
                .name("老人陪护")
                .description("老人陪护服务，包括生活照料、陪伴聊天、协助活动等")
                .basePrice(new BigDecimal("180.00"))
                .durationMinutes(240)
                .requiredSkills(Arrays.asList(SkillType.ELDER_CARE))
                .enabled(true)
                .build());

        serviceItemRepository.save(ServiceItem.builder()
                .name("宠物照料")
                .description("宠物照料服务，包括遛狗、喂食、清洁等")
                .basePrice(new BigDecimal("100.00"))
                .durationMinutes(60)
                .requiredSkills(Arrays.asList(SkillType.PET_CARE))
                .enabled(true)
                .build());

        serviceItemRepository.save(ServiceItem.builder()
                .name("搬家协助")
                .description("搬家协助服务，包括物品打包、搬运、整理等")
                .basePrice(new BigDecimal("300.00"))
                .durationMinutes(240)
                .requiredSkills(Arrays.asList(SkillType.MOVE_HELPER))
                .enabled(true)
                .build());

        log.info("服务项目初始化完成，共 {} 个项目", serviceItemRepository.findAll().size());
    }

    private void initializeServiceWorkers() {
        log.info("初始化服务人员数据...");

        Map<DayOfWeek, List<TimeSlot>> fullTimeSchedule = createFullTimeSchedule();
        Map<DayOfWeek, List<TimeSlot>> morningSchedule = createMorningSchedule();
        Map<DayOfWeek, List<TimeSlot>> afternoonSchedule = createAfternoonSchedule();

        serviceWorkerRepository.save(ServiceWorker.builder()
                .name("张三")
                .phone("13800138001")
                .skills(Arrays.asList(SkillType.HOUSE_CLEANING, SkillType.DEEP_CLEANING, SkillType.WINDOW_CLEANING, SkillType.KITCHEN_CLEANING, SkillType.BATHROOM_CLEANING))
                .serviceAreas(Arrays.asList(ServiceArea.CHAOYANG, ServiceArea.HAIDIAN))
                .availableTimes(fullTimeSchedule)
                .currentTaskCount(0)
                .rating(new BigDecimal("4.8"))
                .totalOrders(156)
                .complaintCount(2)
                .active(true)
                .build());

        serviceWorkerRepository.save(ServiceWorker.builder()
                .name("李四")
                .phone("13800138002")
                .skills(Arrays.asList(SkillType.HOUSE_CLEANING, SkillType.KITCHEN_CLEANING, SkillType.BATHROOM_CLEANING))
                .serviceAreas(Arrays.asList(ServiceArea.FENGTAI, ServiceArea.XICHENG))
                .availableTimes(fullTimeSchedule)
                .currentTaskCount(0)
                .rating(new BigDecimal("4.9"))
                .totalOrders(203)
                .complaintCount(1)
                .active(true)
                .build());

        serviceWorkerRepository.save(ServiceWorker.builder()
                .name("王五")
                .phone("13800138003")
                .skills(Arrays.asList(SkillType.WINDOW_CLEANING, SkillType.DEEP_CLEANING))
                .serviceAreas(Arrays.asList(ServiceArea.HAIDIAN, ServiceArea.CHANGPING))
                .availableTimes(morningSchedule)
                .currentTaskCount(0)
                .rating(new BigDecimal("4.7"))
                .totalOrders(98)
                .complaintCount(3)
                .active(true)
                .build());

        serviceWorkerRepository.save(ServiceWorker.builder()
                .name("赵六")
                .phone("13800138004")
                .skills(Arrays.asList(SkillType.COOKING, SkillType.LAUNDRY, SkillType.HOUSE_CLEANING))
                .serviceAreas(Arrays.asList(ServiceArea.DONGCHENG, ServiceArea.CHAOYANG))
                .availableTimes(fullTimeSchedule)
                .currentTaskCount(0)
                .rating(new BigDecimal("4.6"))
                .totalOrders(125)
                .complaintCount(5)
                .active(true)
                .build());

        serviceWorkerRepository.save(ServiceWorker.builder()
                .name("孙七")
                .phone("13800138005")
                .skills(Arrays.asList(SkillType.CHILD_CARE, SkillType.ELDER_CARE))
                .serviceAreas(Arrays.asList(ServiceArea.XICHENG, ServiceArea.HAIDIAN, ServiceArea.CHAOYANG))
                .availableTimes(afternoonSchedule)
                .currentTaskCount(0)
                .rating(new BigDecimal("5.0"))
                .totalOrders(89)
                .complaintCount(0)
                .active(true)
                .build());

        serviceWorkerRepository.save(ServiceWorker.builder()
                .name("周八")
                .phone("13800138006")
                .skills(Arrays.asList(SkillType.MOVE_HELPER, SkillType.HOUSE_CLEANING))
                .serviceAreas(Arrays.asList(ServiceArea.TONGZHOU, ServiceArea.CHAOYANG, ServiceArea.FENGTAI))
                .availableTimes(fullTimeSchedule)
                .currentTaskCount(0)
                .rating(new BigDecimal("4.5"))
                .totalOrders(67)
                .complaintCount(4)
                .active(true)
                .build());

        serviceWorkerRepository.save(ServiceWorker.builder()
                .name("吴九")
                .phone("13800138007")
                .skills(Arrays.asList(SkillType.PET_CARE, SkillType.HOUSE_CLEANING))
                .serviceAreas(Arrays.asList(ServiceArea.SHUNYI, ServiceArea.CHANGPING, ServiceArea.HAIDIAN))
                .availableTimes(fullTimeSchedule)
                .currentTaskCount(0)
                .rating(new BigDecimal("4.8"))
                .totalOrders(45)
                .complaintCount(1)
                .active(true)
                .build());

        serviceWorkerRepository.save(ServiceWorker.builder()
                .name("郑十")
                .phone("13800138008")
                .skills(Arrays.asList(SkillType.DEEP_CLEANING, SkillType.KITCHEN_CLEANING, SkillType.BATHROOM_CLEANING, SkillType.WINDOW_CLEANING))
                .serviceAreas(Arrays.asList(ServiceArea.DAXING, ServiceArea.FANGSHAN, ServiceArea.FENGTAI))
                .availableTimes(fullTimeSchedule)
                .currentTaskCount(0)
                .rating(new BigDecimal("4.9"))
                .totalOrders(178)
                .complaintCount(2)
                .active(true)
                .build());

        log.info("服务人员初始化完成，共 {} 人", serviceWorkerRepository.findAll().size());
    }

    private Map<DayOfWeek, List<TimeSlot>> createFullTimeSchedule() {
        Map<DayOfWeek, List<TimeSlot>> schedule = new HashMap<>();
        List<TimeSlot> slots = Arrays.asList(
                TimeSlot.builder().startTime(LocalTime.of(8, 0)).endTime(LocalTime.of(12, 0)).build(),
                TimeSlot.builder().startTime(LocalTime.of(12, 0)).endTime(LocalTime.of(18, 0)).build(),
                TimeSlot.builder().startTime(LocalTime.of(18, 0)).endTime(LocalTime.of(22, 0)).build()
        );
        for (DayOfWeek day : DayOfWeek.values()) {
            schedule.put(day, slots);
        }
        return schedule;
    }

    private Map<DayOfWeek, List<TimeSlot>> createMorningSchedule() {
        Map<DayOfWeek, List<TimeSlot>> schedule = new HashMap<>();
        List<TimeSlot> slots = Arrays.asList(
                TimeSlot.builder().startTime(LocalTime.of(8, 0)).endTime(LocalTime.of(14, 0)).build()
        );
        for (DayOfWeek day : DayOfWeek.values()) {
            schedule.put(day, slots);
        }
        return schedule;
    }

    private Map<DayOfWeek, List<TimeSlot>> createAfternoonSchedule() {
        Map<DayOfWeek, List<TimeSlot>> schedule = new HashMap<>();
        List<TimeSlot> slots = Arrays.asList(
                TimeSlot.builder().startTime(LocalTime.of(14, 0)).endTime(LocalTime.of(22, 0)).build()
        );
        for (DayOfWeek day : DayOfWeek.values()) {
            schedule.put(day, slots);
        }
        return schedule;
    }
}
