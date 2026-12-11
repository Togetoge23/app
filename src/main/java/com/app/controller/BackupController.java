package com.app.controller;

import com.app.dto.BackupDto;
import com.app.service.SmartOrderSession;
import com.app.service.BackupService;
import java.io.IOException;
import java.util.List;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.context.annotation.RequestScope;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tools.jackson.databind.ObjectMapper;

/**
 * バックアップ画面を表示し、JSON のダウンロード、復元、データ初期化を受け付けます。
 *
 * @author Toge23
 */
@Controller
@RequestScope
public class BackupController {
    private final SmartOrderSession session;
    private final BackupService service;
    private final SmartOrderChanges changes;
    private final ObjectMapper mapper;

    public BackupController(SmartOrderSession session, BackupService service, SmartOrderChanges changes, ObjectMapper mapper) {
        this.session = session;
        this.service = service;
        this.changes = changes;
        this.mapper = mapper;
    }

    @GetMapping(value = "/", params = "page=backup")
    public String show(Model model) {
        synchronized (session) {
            SmartOrderPages.populate(model, "backup", session);
        }
        return "index";
    }

    @GetMapping("/backup/download")
    @ResponseBody
    public ResponseEntity<BackupDto> download() {
        synchronized (session) {
            return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=smart-order-backup.json")
                    .cacheControl(CacheControl.noStore()).body(service.backup());
        }
    }

    @PostMapping("/backup/restore")
    public String restore(@RequestParam MultipartFile file, @RequestParam long version, RedirectAttributes flash) {
        return changes.apply(version, "backup", flash, () -> {
            try (var input = file.getInputStream()) {
                service.restore(mapper.readValue(input, BackupDto.class));
            } catch (IOException | RuntimeException e) {
                throw new IllegalArgumentException("バックアップ形式が正しくありません。");
            }
        });
    }

    @PostMapping("/backup/reset")
    public String reset(@RequestParam long version, RedirectAttributes flash) {
        return changes.apply(version, "backup", flash, () -> service.restore(new BackupDto(List.of(), List.of(), null, null)));
    }
}
