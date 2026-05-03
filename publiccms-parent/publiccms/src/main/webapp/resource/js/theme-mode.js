(function($) {
    var THEME_MODE_LIGHT = "light";
    var THEME_MODE_DARK = "dark";
    var THEME_COOKIE_NAME = "dwz_theme_mode";
    var THEME_CHANGE_EVENT = "themeModeChange";

    function getThemeModeFromCookie() {
        if ("function" === typeof $.cookie) {
            return $.cookie(THEME_COOKIE_NAME);
        }
        return null;
    }

    function applyThemeMode(mode) {
        var $html = $("html");
        if (mode === THEME_MODE_DARK) {
            $html.attr("data-theme", "dark");
        } else {
            $html.removeAttr("data-theme");
        }
    }

    function initThemeModeFromCookie() {
        var mode = getThemeModeFromCookie();
        if (mode) {
            applyThemeMode(mode);
        }
    }

    function notifyParentThemeChange(mode) {
        if (window.parent && window.parent !== window) {
            try {
                window.parent.postMessage({
                    type: THEME_CHANGE_EVENT,
                    mode: mode
                }, "*");
            } catch (e) {
            }
        }
    }

    function notifyIframesThemeChange(mode) {
        $("iframe").each(function() {
            try {
                this.contentWindow.postMessage({
                    type: THEME_CHANGE_EVENT,
                    mode: mode
                }, "*");
            } catch (e) {
            }
        });
    }

    function listenForThemeMessages() {
        $(window).on("message", function(e) {
            var event = e.originalEvent;
            if (event.data && event.data.type === THEME_CHANGE_EVENT) {
                applyThemeMode(event.data.mode);
                if ("function" === typeof $.cookie) {
                    $.cookie(THEME_COOKIE_NAME, event.data.mode, { expires: 365, path: '/' });
                }
            }
        });
    }

    window.ThemeMode = {
        init: function() {
            initThemeModeFromCookie();
            listenForThemeMessages();
        },
        apply: function(mode) {
            applyThemeMode(mode);
            notifyIframesThemeChange(mode);
        },
        getMode: function() {
            return getThemeModeFromCookie() || THEME_MODE_LIGHT;
        },
        isDark: function() {
            return $("html").attr("data-theme") === "dark";
        }
    };

    $(document).ready(function() {
        window.ThemeMode.init();
    });

})(jQuery);
