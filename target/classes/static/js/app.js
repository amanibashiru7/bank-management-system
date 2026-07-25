// ===== Bank Management System - UI helpers =====

document.addEventListener('DOMContentLoaded', function () {
    initSidebar();
    initDropdowns();
    initDarkMode();
    autoDismissToasts();
});

// Sidebar toggle (mobile) with overlay backdrop
function initSidebar() {
    const toggle = document.querySelector('.menu-toggle');
    const sidebar = document.getElementById('sidebar') || document.querySelector('.sidebar');
    const overlay = document.getElementById('sidebarOverlay');

    function openSidebar() {
        if (!sidebar) return;
        sidebar.classList.add('open');
        if (overlay) overlay.classList.add('show');
        document.body.classList.add('sidebar-open');
    }
    function closeSidebar() {
        if (!sidebar) return;
        sidebar.classList.remove('open');
        if (overlay) overlay.classList.remove('show');
        document.body.classList.remove('sidebar-open');
    }

    if (toggle) {
        toggle.addEventListener('click', function (e) {
            e.stopPropagation();
            if (sidebar && sidebar.classList.contains('open')) {
                closeSidebar();
            } else {
                openSidebar();
            }
        });
    }
    if (overlay) overlay.addEventListener('click', closeSidebar);

    // Close when a nav link is tapped on mobile
    if (sidebar) {
        sidebar.querySelectorAll('.sidebar-nav a').forEach(function (link) {
            link.addEventListener('click', function () {
                if (window.innerWidth <= 992) closeSidebar();
            });
        });
    }

    // Close on Escape and reset on resize to desktop
    document.addEventListener('keydown', function (e) {
        if (e.key === 'Escape') closeSidebar();
    });
    window.addEventListener('resize', function () {
        if (window.innerWidth > 992) closeSidebar();
    });
}

// Profile dropdown
function initDropdowns() {
    document.querySelectorAll('.dropdown-toggle').forEach(btn => {
        btn.addEventListener('click', (e) => {
            e.stopPropagation();
            const menu = btn.nextElementSibling;
            document.querySelectorAll('.dropdown-menu').forEach(m => {
                if (m !== menu) m.classList.remove('open');
            });
            menu.classList.toggle('open');
        });
    });
    document.addEventListener('click', () => {
        document.querySelectorAll('.dropdown-menu').forEach(m => m.classList.remove('open'));
    });
}

// Dark mode toggle (persisted in memory for the session via a cookie)
function initDarkMode() {
    const saved = getCookie('bms-dark');
    if (saved === '1') document.body.classList.add('dark');

    const toggle = document.getElementById('darkModeToggle');
    if (toggle) {
        updateDarkIcon(toggle);
        toggle.addEventListener('click', () => {
            document.body.classList.toggle('dark');
            setCookie('bms-dark', document.body.classList.contains('dark') ? '1' : '0', 30);
            updateDarkIcon(toggle);
        });
    }
}
function updateDarkIcon(toggle) {
    const icon = toggle.querySelector('i');
    if (!icon) return;
    if (document.body.classList.contains('dark')) {
        icon.className = 'bi bi-sun';
    } else {
        icon.className = 'bi bi-moon-stars';
    }
}

// Auto-dismiss toasts
function autoDismissToasts() {
    document.querySelectorAll('.toast').forEach(toast => {
        setTimeout(() => {
            toast.style.transition = 'opacity .4s';
            toast.style.opacity = '0';
            setTimeout(() => toast.remove(), 400);
        }, 4000);
    });
}

// Modal helpers
function openModal(id) {
    const m = document.getElementById(id);
    if (m) m.classList.add('open');
}
function closeModal(id) {
    const m = document.getElementById(id);
    if (m) m.classList.remove('open');
}
function resetAndOpenModal(id, formId) {
    const form = document.getElementById(formId);
    if (form) {
        form.reset();
        const idField = form.querySelector('input[name="id"]');
        if (idField) idField.value = '';
    }
    openModal(id);
}

// Confirmation dialog wrapper
function confirmAction(message) {
    return window.confirm(message || 'Are you sure you want to proceed?');
}

// Loading spinner on form submit
function showSpinner() {
    const s = document.getElementById('spinnerOverlay');
    if (s) s.classList.add('show');
}

// Cookie utils
function setCookie(name, value, days) {
    const d = new Date();
    d.setTime(d.getTime() + (days * 24 * 60 * 60 * 1000));
    document.cookie = name + '=' + value + ';expires=' + d.toUTCString() + ';path=/';
}
function getCookie(name) {
    const match = document.cookie.match('(^|;)\\s*' + name + '\\s*=\\s*([^;]+)');
    return match ? match.pop() : '';
}
