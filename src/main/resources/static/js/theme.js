// Same key as the Angular app, so the choice is shared. Dark by default.
(function () {
    const KEY = 'stagetrack-theme';
    const root = document.documentElement;
    try { root.dataset.theme = localStorage.getItem(KEY) === 'light' ? 'light' : 'dark'; }
    catch (e) { root.dataset.theme = 'dark'; }
    document.addEventListener('DOMContentLoaded', function () {
        const button = document.getElementById('theme-toggle');
        if (!button) return;
        button.addEventListener('click', function () {
            root.dataset.theme = root.dataset.theme === 'dark' ? 'light' : 'dark';
            try { localStorage.setItem(KEY, root.dataset.theme); } catch (e) { /* not saved */ }
        });
    });
})();
