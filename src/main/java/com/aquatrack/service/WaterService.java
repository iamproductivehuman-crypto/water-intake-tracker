package com.aquatrack.service;

import com.aquatrack.model.Account;
import com.aquatrack.model.WaterEntry;
import com.aquatrack.repository.WaterEntryRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class WaterService {

    private final WaterEntryRepository entries;
    private final Clock clock;

    public WaterService(WaterEntryRepository entries, Clock clock) {
        this.entries = entries;
        this.clock = clock;
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    public void add(Account account, int amountMl) {
        entries.save(new WaterEntry(account, amountMl,
                LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS)));
    }

    /** Deletes the entry only if it belongs to this account. */
    public void delete(Long accountId, Long entryId) {
        entries.findOwned(entryId, accountId).ifPresent(entries::delete);
    }

    @Transactional(readOnly = true)
    public List<WaterEntry> entriesOn(Long accountId, LocalDate date) {
        return entries.findForAccount(accountId, date.atStartOfDay(), date.plusDays(1).atStartOfDay());
    }

    /** One summary per day, oldest first, ending today. */
    @Transactional(readOnly = true)
    public List<DaySummary> lastDays(Account account, int days) {
        LocalDate start = today().minusDays(days - 1L);
        Map<LocalDate, Integer> totals = totalsByDay(account.getId(), start);
        List<DaySummary> result = new ArrayList<>(days);
        for (int i = 0; i < days; i++) {
            LocalDate date = start.plusDays(i);
            result.add(new DaySummary(date, totals.getOrDefault(date, 0), account.getDailyGoalMl()));
        }
        return result;
    }

    /** Consecutive days the goal was met. Today counts only once it has been met. */
    @Transactional(readOnly = true)
    public int streak(Account account) {
        Map<LocalDate, Integer> totals = totalsByDay(account.getId(), today().minusDays(365));
        LocalDate date = today();
        if (totals.getOrDefault(date, 0) < account.getDailyGoalMl()) {
            date = date.minusDays(1);
        }
        int streak = 0;
        while (totals.getOrDefault(date, 0) >= account.getDailyGoalMl()) {
            streak++;
            date = date.minusDays(1);
        }
        return streak;
    }

    /** Total intake today for every account that logged something. */
    @Transactional(readOnly = true)
    public Map<Long, Integer> todayTotalsByAccount() {
        return entries.findAllBetween(today().atStartOfDay(), today().plusDays(1).atStartOfDay()).stream()
                .collect(Collectors.groupingBy(e -> e.getAccount().getId(),
                        Collectors.summingInt(WaterEntry::getAmountMl)));
    }

    @Transactional(readOnly = true)
    public List<WaterEntry> allEntries(Long accountId) {
        return entries.findForAccount(accountId,
                LocalDate.of(2000, 1, 1).atStartOfDay(), today().plusDays(1).atStartOfDay());
    }

    /** Minutes since the latest entry today, or -1 if nothing was logged today. */
    public long minutesSince(List<WaterEntry> todayNewestFirst) {
        if (todayNewestFirst.isEmpty()) {
            return -1;
        }
        return ChronoUnit.MINUTES.between(todayNewestFirst.get(0).getConsumedAt(), LocalDateTime.now(clock));
    }

    private Map<LocalDate, Integer> totalsByDay(Long accountId, LocalDate from) {
        return entries.findForAccount(accountId, from.atStartOfDay(), today().plusDays(1).atStartOfDay()).stream()
                .collect(Collectors.groupingBy(e -> e.getConsumedAt().toLocalDate(),
                        Collectors.summingInt(WaterEntry::getAmountMl)));
    }
}
