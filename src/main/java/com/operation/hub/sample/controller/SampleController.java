package com.operation.hub.sample.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** 퍼블(샘플) 화면. 화면별로 뷰 이름만 반환한다. */
@Controller
public class SampleController {

    @GetMapping("/")
    public String home() {
        return "sample/home";
    }

    @GetMapping("/sample/adm/cse-list")
    public String cseList() {
        return "sample/adm/cse-list";
    }

    @GetMapping("/sample/adm/cse-dispatch-724")
    public String cseDispatch() {
        return "sample/adm/cse-dispatch";
    }

    @GetMapping("/sample/egn/dispatch-history")
    public String dispatchHistory() {
        return "sample/egn/dispatch-history";
    }

    @GetMapping("/sample/egn/duty-ct-sg")
    public String dutyCtSg(Model model) {
        model.addAttribute("modality", "CT");
        model.addAttribute("region", "SG");
        return "sample/egn/duty";
    }

    @GetMapping("/sample/egn/duty-ct-rw")
    public String dutyCtRw(Model model) {
        model.addAttribute("modality", "CT");
        model.addAttribute("region", "RW");
        return "sample/egn/duty";
    }

    @GetMapping("/sample/egn/weekly")
    public String weekly() {
        return "sample/egn/weekly";
    }

    @GetMapping("/sample/egn/daily")
    public String daily() {
        return "sample/egn/daily";
    }

    @GetMapping("/sample/adm/skill-dashboard")
    public String skillDashboard() {
        return "sample/adm/skill-dashboard";
    }

    @GetMapping("/sample/adm/pmts")
    public String pmts() {
        return "sample/adm/pmts";
    }

    @GetMapping("/sample/service-car/record")
    public String carRecord() {
        return "sample/service-car/record";
    }

    @GetMapping("/sample/service-car/manage")
    public String carManage() {
        return "sample/service-car/manage";
    }

    @GetMapping("/sample/service-car/stats")
    public String carStats() {
        return "sample/service-car/stats";
    }

    @GetMapping("/sample/adm/hr-table")
    public String hrTable() {
        return "sample/adm/hr-table";
    }

    @GetMapping("/sample/egn/schedule")
    public String schedule() {
        return "sample/egn/schedule";
    }

    @GetMapping("/sample/egn/schedule-all")
    public String scheduleAll() {
        return "sample/egn/schedule-all";
    }

    @GetMapping("/sample/user/sso-login")
    public String login() {
        return "sample/user/login";
    }

    /** 계정 정보 팝업 조각 (My Account, 로그인 화면의 계정 등록 요청) */
    @GetMapping("/sample/com/account-form")
    public String accountForm() {
        return "sample/com/_account-modal";
    }

    @GetMapping("/sample/egn/sk-request")
    public String skRequest() {
        return "sample/sk/request";
    }

    @GetMapping("/sample/adm/sk-request-list")
    public String skRequestList() {
        return "sample/sk/request-list";
    }

    @GetMapping("/sample/egn/ruh-triggering")
    public String ruhTriggering() {
        return "sample/ruh/triggering";
    }

    @GetMapping("/sample/adm/ruh-triggering-list")
    public String ruhTriggeringList() {
        return "sample/ruh/triggering-list";
    }

    @GetMapping("/sample/adm/cse-dispatch")
    public String availableCseSearch() {
        return "sample/dispatch/cse";
    }

    @GetMapping("/sample/adm/cse-dispatch-history")
    public String cseDispatchHistory() {
        return "sample/dispatch/history";
    }
}
