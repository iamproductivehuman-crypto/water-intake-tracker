(function () {
    var box = document.getElementById("reminder");
    var interval = Number(box.dataset.interval);
    var since = Number(box.dataset.since);
    if (!interval) {
        return;
    }
    // With nothing logged today, count from the moment the page was opened.
    var wait = since < 0 ? interval : Math.max(interval - since, 0);
    setTimeout(function () {
        box.hidden = false;
        document.title = "Drink water - AquaTrack";
    }, wait * 60000);
})();
