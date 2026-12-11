package com.app.controller;

import com.app.service.SmartOrderSession;
import org.springframework.ui.Model;

/**
 * 各画面で使うページ名、データのバージョン、発注対象日をモデルに設定します。
 *
 * @author Toge23
 */
final class SmartOrderPages {
    private SmartOrderPages() {}

    static void populate(Model model, String page, SmartOrderSession session) {
        model.addAttribute("page", page);
        model.addAttribute("version", session.version());
        model.addAttribute("date", session.date());
    }
}
