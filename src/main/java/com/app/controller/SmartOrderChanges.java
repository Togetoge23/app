package com.app.controller;

import com.app.service.SmartOrderSession;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * セッション内の更新を実行し、処理結果のメッセージをリダイレクト先へ渡します。
 *
 * @author Toge23
 */
@Component
@RequestScope
class SmartOrderChanges {
    private final SmartOrderSession session;

    SmartOrderChanges(SmartOrderSession session) {
        this.session = session;
    }

    String apply(long version, String page, RedirectAttributes flash, Runnable action) {
        try {
            session.change(version, action);
            flash.addFlashAttribute("message", "保存しました。");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("message", e.getMessage());
        }
        return redirect(page, flash);
    }

    static String redirect(String page, RedirectAttributes flash) {
        flash.addAttribute("page", page);
        return "redirect:/";
    }
}
