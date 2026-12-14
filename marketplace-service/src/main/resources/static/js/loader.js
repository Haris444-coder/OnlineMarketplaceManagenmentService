
// Shows the loading animation (pointer moving around the folder)
// while pages load and when navigating.

// The loader only appears if a page takes longer than half a second,
// so fast pages open cleanly without a flash.

(function () {
    var loader = document.getElementById("page-loader");
    if (!loader) return;

    var DELAY = 500; // milliseconds to wait before showing the loader
    var timer = null;

    function showSoon() {
        clearTimeout(timer);
        timer = setTimeout(function () { loader.classList.remove("hidden"); }, DELAY);
    }
    function hide() {
        clearTimeout(timer);
        loader.classList.add("hidden");
    }

    // if this page itself is slow to finish loading, show the loader
    showSoon();
    window.addEventListener("load", hide);
    // hide again if the user comes back with the Back button
    window.addEventListener("pageshow", hide);

    // clicking a link to another page in the app
    document.addEventListener("click", function (e) {
        var link = e.target.closest("a");
        if (link && link.href && link.origin === location.origin && !link.target) {
            showSoon();
        }
    });

    // submitting a form (unless validation or a confirm box cancelled it)
    document.addEventListener("submit", function (e) {
        if (!e.defaultPrevented) showSoon();
    });
})();
