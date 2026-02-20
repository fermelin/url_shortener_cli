package com.example.shortener.cli;

import com.example.shortener.config.AppConfig;
import com.example.shortener.service.LinkAccessException;
import com.example.shortener.service.LinkService;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Консольный интерфейс приложения.
 * <p>
 * Команды:
 * - create <url> <limit>
 * - open <shortLink>
 * - exit
 */
public final class Main {

    /**
     * Как часто проверять истечение TTL в фоне.
     */
    private static final long TTL_CHECK_INTERVAL_MILLIS = 1000;

    public static void main(String[] args) throws IOException {
        AppConfig config = new AppConfig();
        LinkService service = new LinkService(config);

        ScheduledExecutorService ttlWatcher = startTtlWatcher(service);

        System.out.println("Сервис сокращения ссылок запущен.");
        System.out.println("Команды:");
        System.out.println("  create <url> <limit>     — создать короткую ссылку");
        System.out.println("  open <shortLink>         — перейти по короткой ссылке (например, https://clck.ru/AbC123)");
        System.out.println("  exit                     — выход");

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("> ");
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split(" +");
                String cmd = parts[0].toLowerCase();

                try {
                    switch (cmd) {
                        case "create" -> handleCreate(service, parts);
                        case "open" -> handleOpen(service, parts);
                        case "exit" -> {
                            return;
                        }
                        default -> System.out.println("Неизвестная команда. Введите create/open/exit.");
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("Ошибка ввода: " + e.getMessage());
                } catch (LinkAccessException e) {
                    System.out.println("Недоступно: " + e.getMessage());
                }
            }
        } finally {
            ttlWatcher.shutdownNow();
        }
    }

    /**
     * Запускает фоновый поток, который уведомляет о протухших ссылках.
     */
    private static ScheduledExecutorService startTtlWatcher(LinkService service) {
        ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "ttl-watcher");
            t.setDaemon(true);
            return t;
        });

        executor.scheduleAtFixedRate(() -> {
            List<String> expired = service.expireAndGetCodes();
            for (String code : expired) {
                System.out.println();
                System.out.println("Уведомление: срок действия ссылки истек: " + service.formatShortLink(code));
                System.out.print("> ");
            }
        }, TTL_CHECK_INTERVAL_MILLIS, TTL_CHECK_INTERVAL_MILLIS, TimeUnit.MILLISECONDS);

        return executor;
    }

    private static void handleCreate(LinkService service, String[] parts) {
        if (parts.length < 3) {
            throw new IllegalArgumentException("Формат: create <url> <limit>");
        }
        String url = parts[1];
        int limit = Integer.parseInt(parts[2]);

        String code = service.create(url, limit);
        System.out.println("Короткая ссылка: " + service.formatShortLink(code));
    }

    private static void handleOpen(LinkService service, String[] parts) throws IOException {
        if (parts.length < 2) {
            throw new IllegalArgumentException("Формат: open <shortLink>");
        }
        String shortLink = parts[1];
        service.openByShortLink(shortLink);
        System.out.println("Открыто в браузере.");
    }
}
