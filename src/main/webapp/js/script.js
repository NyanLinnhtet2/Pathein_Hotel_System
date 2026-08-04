/* =====================================================================
   Pathein Hotel & Guest House Information System
   script.js — Consolidated JavaScript for all JSP pages
   ===================================================================== */

document.addEventListener("DOMContentLoaded", function () {
    initHeaderShadow();
    initAmenityFilter();
    initClientFilters();
    initGallery();
    initDeleteConfirm();
    initAuthToggleV2();
    initPasswordToggleV2();
    initStarRatingWidget();
    initRoomTypeRemoveButtons();
    initHotelTypeAware();
    initDirectionsButton();
    initStickySearch();
    initAdminTypeFilter();
	initSearchToggle();
	initHeaderOffset();
	initScrollTopButton();
});

/* ---------------------------------------------------------------------
   1+2. Hotel Card Filtering (index.jsp) — Amenity checkboxes + Type/Price
   --------------------------------------------------------------------- */
function initAmenityFilter() {
    var checkboxes = document.querySelectorAll(".amenity-pill input[type='checkbox']");
    if (checkboxes.length === 0) {
        return;
    }
    checkboxes.forEach(function (checkbox) {
        checkbox.addEventListener("change", filterHotelCards);
    });
}

function initClientFilters() {
    var typeEl = document.getElementById("filterType");
    var minEl = document.getElementById("minPrice");
    var maxEl = document.getElementById("maxPrice");

    if (!typeEl && !minEl && !maxEl) {
        return;
    }

    if (typeEl) { typeEl.addEventListener("change", filterHotelCards); }
    if (minEl) { minEl.addEventListener("input", filterHotelCards); }
    if (maxEl) { maxEl.addEventListener("input", filterHotelCards); }
}

function filterHotelCards() {
    var checkedAmenities = Array.prototype.slice
        .call(document.querySelectorAll(".amenity-pill input[type='checkbox']:checked"))
        .map(function (el) { return el.value; });

    var typeEl = document.getElementById("filterType");
    var minEl = document.getElementById("minPrice");
    var maxEl = document.getElementById("maxPrice");
    var errorEl = document.getElementById("budgetErrorMsg");
    var emptyMsg = document.getElementById("clientEmptyMsg");
    var serverEmptyMsg = document.getElementById("serverEmptyMsg");

    var numericPattern = /^\d*\.?\d*$/;
    var typeVal = typeEl ? typeEl.value : "";
    var minRaw = minEl ? minEl.value.trim() : "";
    var maxRaw = maxEl ? maxEl.value.trim() : "";

    if (errorEl) { errorEl.textContent = ""; }

    if ((minRaw && !numericPattern.test(minRaw)) || (maxRaw && !numericPattern.test(maxRaw))) {
        if (errorEl) { errorEl.textContent = "Budget တွင် ဂဏန်းများသာ ရိုက်ထည့်ပါ။"; }
        return;
    }

    var hasMin = minRaw !== "";
    var hasMax = maxRaw !== "";
    var minVal = hasMin ? parseFloat(minRaw) : null;
    var maxVal = hasMax ? parseFloat(maxRaw) : null;

    if (hasMin && hasMax && minVal > maxVal && errorEl) {
        errorEl.textContent = "အနည်းဆုံးဈေးသည် အများဆုံးဈေးထက် ကျော်လွန်နေပါသည်။";
    }

    var cards = document.querySelectorAll("#hotelList .hotel-card");
    var visibleCount = 0;

    cards.forEach(function (card) {
        var visible = true;

        var matchesAmenities = checkedAmenities.every(function (amenity) {
            return card.getAttribute("data-" + amenity) === "true";
        });
        if (!matchesAmenities) { visible = false; }

        if (visible && typeVal && card.getAttribute("data-type") !== typeVal) {
            visible = false;
        }

        var hotelMin = parseFloat(card.getAttribute("data-min-price"));
        var hotelMax = parseFloat(card.getAttribute("data-max-price"));

        if (visible && hasMin && !isNaN(hotelMax) && hotelMax < minVal) {
            visible = false;
        }
        if (visible && hasMax && !isNaN(hotelMin) && hotelMin > maxVal) {
            visible = false;
        }

        card.style.display = visible ? "" : "none";
        if (visible) { visibleCount++; }
    });

    if (serverEmptyMsg) { serverEmptyMsg.style.display = "none"; }
    if (emptyMsg) {
        emptyMsg.style.display = (visibleCount === 0 && cards.length > 0) ? "" : "none";
    }
}

/* ---------------------------------------------------------------------
   GALLERY — Click thumbnails + Auto-Slideshow (No extra UI)
   --------------------------------------------------------------------- */
function initGallery() {
    var heroContainer = document.querySelector(".detail-hero-image");
    var isBackgroundMode = true;
    var mainImg = heroContainer;

    if (!mainImg) {
        return;
    }

    var thumbs = document.querySelectorAll(".detail-thumb");
    if (thumbs.length === 0) {
        return;
    }

    var currentIndex = 0;
    var imageUrls = [];

    thumbs.forEach(function (thumb, index) {
        var url = thumb.getAttribute("data-main") || thumb.src;
        if (url) {
            imageUrls.push(url);
        }
        if (thumb.classList.contains("active")) {
            currentIndex = index;
        }
    });

    if (currentIndex === 0 && !thumbs[0].classList.contains("active")) {
        thumbs[0].classList.add("active");
    }

    var slideInterval = 4000;
    var autoSlideTimer = null;
    var isPaused = false;
    var pauseTimeout = null;

    function goToImage(index, userInteracted) {
        if (index < 0) index = 0;
        if (index >= thumbs.length) index = thumbs.length - 1;
        if (index === currentIndex) return;

        currentIndex = index;
        var targetUrl = imageUrls[index] || thumbs[index].src;

        mainImg.style.backgroundImage = "url('" + targetUrl + "')";

        thumbs.forEach(function (t, i) {
            t.classList.toggle("active", i === index);
        });

        if (userInteracted) {
            pauseAutoSlide();
        }
    }

    function pauseAutoSlide() {
        if (autoSlideTimer) {
            clearInterval(autoSlideTimer);
            autoSlideTimer = null;
        }
        isPaused = true;

        if (pauseTimeout) {
            clearTimeout(pauseTimeout);
        }
        pauseTimeout = setTimeout(function () {
            resumeAutoSlide();
        }, 3000);
    }

    function resumeAutoSlide() {
        if (autoSlideTimer) {
            clearInterval(autoSlideTimer);
            autoSlideTimer = null;
        }
        isPaused = false;
        if (pauseTimeout) {
            clearTimeout(pauseTimeout);
            pauseTimeout = null;
        }
        startAutoSlide();
    }

    function startAutoSlide() {
        if (autoSlideTimer) {
            clearInterval(autoSlideTimer);
        }
        if (thumbs.length <= 1) return;

        autoSlideTimer = setInterval(function () {
            if (!isPaused) {
                var nextIndex = (currentIndex + 1) % thumbs.length;
                goToImage(nextIndex, false);
            }
        }, slideInterval);
    }

    thumbs.forEach(function (thumb, index) {
        thumb.addEventListener("click", function () {
            goToImage(index, true);
        });
    });

    var touchStartX = 0;
    var touchStartY = 0;
    var isSwiping = false;

    mainImg.addEventListener("touchstart", function (e) {
        touchStartX = e.changedTouches[0].screenX;
        touchStartY = e.changedTouches[0].screenY;
        isSwiping = false;
    }, { passive: true });

    mainImg.addEventListener("touchmove", function (e) {
        var deltaX = Math.abs(e.changedTouches[0].screenX - touchStartX);
        var deltaY = Math.abs(e.changedTouches[0].screenY - touchStartY);
        if (deltaX > 10 || deltaY > 10) {
            isSwiping = true;
        }
    }, { passive: true });

    mainImg.addEventListener("touchend", function (e) {
        if (!isSwiping) return;

        var endX = e.changedTouches[0].screenX;
        var deltaX = endX - touchStartX;

        if (Math.abs(deltaX) > 50) {
            if (deltaX < 0) {
                goToImage(currentIndex + 1, true);
            } else {
                goToImage(currentIndex - 1, true);
            }
        }
    }, { passive: true });

    document.addEventListener("keydown", function (e) {
        var rect = mainImg.getBoundingClientRect();
        if (rect.bottom < 0 || rect.top > window.innerHeight) {
            return;
        }

        if (e.key === "ArrowLeft") {
            e.preventDefault();
            goToImage(currentIndex - 1, true);
        } else if (e.key === "ArrowRight") {
            e.preventDefault();
            goToImage(currentIndex + 1, true);
        }
    });

    var galleryContainer = document.querySelector(".detail-hero");
    if (galleryContainer) {
        galleryContainer.addEventListener("mouseenter", function () {
            if (autoSlideTimer) {
                clearInterval(autoSlideTimer);
                autoSlideTimer = null;
            }
            isPaused = true;
        });

        galleryContainer.addEventListener("mouseleave", function () {
            if (pauseTimeout) {
                clearTimeout(pauseTimeout);
            }
            pauseTimeout = setTimeout(function () {
                resumeAutoSlide();
            }, 3000);
        });
    }

    if (isBackgroundMode && imageUrls.length > 0) {
        var firstUrl = imageUrls[0] || thumbs[0].src;
        if (mainImg.style.backgroundImage === "" || mainImg.style.backgroundImage === "none") {
            mainImg.style.backgroundImage = "url('" + firstUrl + "')";
        }
    }

    if (thumbs.length > 1) {
        startAutoSlide();
    }

    window.addEventListener("beforeunload", function () {
        if (autoSlideTimer) {
            clearInterval(autoSlideTimer);
            autoSlideTimer = null;
        }
        if (pauseTimeout) {
            clearTimeout(pauseTimeout);
            pauseTimeout = null;
        }
    });
}

/* ---------------------------------------------------------------------
   4. Delete Confirm (adminDashboard.jsp)
   --------------------------------------------------------------------- */
function initDeleteConfirm() {
    var forms = document.querySelectorAll(".delete-form");
    if (forms.length === 0) {
        return;
    }

    forms.forEach(function (form) {
        form.addEventListener("submit", function (e) {
            if (!confirm("ဒီ Hotel/Guest House ကို ဖျက်ချင်တာ သေချာပါသလား? ဆက်စပ် Amenities/Images/Room Types/Ratings အားလုံး ပါဖျက်သွားပါမည်။")) {
                e.preventDefault();
            }
        });
    });
}

/* ---------------------------------------------------------------------
   5. Sticky Header Shadow-on-scroll
   --------------------------------------------------------------------- */
function initHeaderShadow() {
    var header = document.querySelector(".site-header");
    if (!header) {
        return;
    }

    window.addEventListener("scroll", function () {
        if (window.scrollY > 8) {
            header.style.boxShadow = "0 4px 20px rgba(44, 62, 80, 0.18)";
        } else {
            header.style.boxShadow = "";
        }
    });
}

/* ---------------------------------------------------------------------
   6. Room Type Dynamic Rows (adminAddHotel.jsp / adminEditHotel.jsp)
   --------------------------------------------------------------------- */
function addRoomTypeRow() {
    var container = document.getElementById("roomTypesContainer");
    if (!container) {
        return;
    }

    var rows = container.querySelectorAll(".room-type-row");
    if (rows.length === 0) {
        return;
    }

    var newRow = rows[rows.length - 1].cloneNode(true);

    newRow.querySelectorAll("input[type='text'], input[type='number']").forEach(function (input) {
        input.value = "";
    });

    var capacitySelect = newRow.querySelector("select[name='roomCapacity[]']");
    if (capacitySelect) {
        capacitySelect.value = "2";
    }

    var durationSelect = newRow.querySelector("select[name='roomDurationType[]']");
    if (durationSelect) {
        durationSelect.value = "Overnight";
    }

    container.appendChild(newRow);
}

function removeRoomTypeRow(button) {
    var container = document.getElementById("roomTypesContainer");
    if (!container) {
        return;
    }

    var rows = container.querySelectorAll(".room-type-row");
    if (rows.length <= 1) {
        alert("အနည်းဆုံး Room Type တစ်ခု ကျန်ရှိရပါမည် — Hotel/Guest House ကို ဈေးနှုန်း Filter ထဲ မြင်ရဖို့ လိုအပ်ပါသည်။");
        return;
    }

    var row = button.closest(".room-type-row");
    if (row) {
        row.remove();
    }
}

function initRoomTypeRemoveButtons() {
    // Intentionally empty
}

/* ---------------------------------------------------------------------
   6b. Type-Aware Form (adminAddHotel.jsp / adminEditHotel.jsp)
   --------------------------------------------------------------------- */
function initHotelTypeAware() {
    var typeSelect = document.getElementById("type");
    if (!typeSelect) {
        return;
    }

    var hotelOnlyLabels = document.querySelectorAll(".hotel-only-amenity");
    var submitBtn = document.getElementById("hotelSubmitBtn");
    var pageHeading = document.getElementById("pageHeading");

    typeSelect.addEventListener("change", function () {
        var isGuestHouse = typeSelect.value === "Guest House";

        hotelOnlyLabels.forEach(function (label) {
            var checkbox = label.querySelector("input[type='checkbox']");
            if (isGuestHouse) {
                label.style.display = "none";
                if (checkbox) {
                    checkbox.checked = false;
                }
            } else {
                label.style.display = "";
            }
        });

        if (submitBtn) {
            var hotelLabel = submitBtn.getAttribute("data-label-hotel");
            var guesthouseLabel = submitBtn.getAttribute("data-label-guesthouse");
            if (hotelLabel && guesthouseLabel) {
                submitBtn.textContent = isGuestHouse ? guesthouseLabel : hotelLabel;
            }
        }

        if (pageHeading) {
            var headingHotelLabel = pageHeading.getAttribute("data-label-hotel");
            var headingGuesthouseLabel = pageHeading.getAttribute("data-label-guesthouse");
            if (headingHotelLabel && headingGuesthouseLabel) {
                pageHeading.textContent = isGuestHouse ? headingGuesthouseLabel : headingHotelLabel;
            }
        }
    });
}

/* ---------------------------------------------------------------------
   7. Auth Toggle V2 (auth.jsp)
   Panel တွေက id="loginPanel" / id="signupPanel" ဖြစ်ပြီး Show/Hide ကို
   Inline style="display:none" နဲ့ ထိန်းထားသည် — class-based (.active)
   toggle မဟုတ်ဘဲ style.display ကို တိုက်ရိုက် ပြောင်းရမည်
   --------------------------------------------------------------------- */
function initAuthToggleV2() {
    var links = document.querySelectorAll(".switch-link");
    if (links.length === 0) {
        return;
    }

    var loginPanel = document.getElementById("loginPanel");
    var signupPanel = document.getElementById("signupPanel");

    links.forEach(function (link) {
        link.addEventListener("click", function (e) {
            e.preventDefault();
            var target = link.getAttribute("data-tab");

            if (target === "login") {
                if (loginPanel) loginPanel.style.display = "";
                if (signupPanel) signupPanel.style.display = "none";
            } else if (target === "signup") {
                if (signupPanel) signupPanel.style.display = "";
                if (loginPanel) loginPanel.style.display = "none";
            }
        });
    });
}

/* ---------------------------------------------------------------------
   8. Password Show/Hide Eye Toggle (auth.jsp)
   --------------------------------------------------------------------- */
function initPasswordToggleV2() {
    var toggles = document.querySelectorAll(".toggle-eye");
    if (toggles.length === 0) {
        return;
    }

    toggles.forEach(function (btn) {
        btn.addEventListener("click", function () {
            var input = document.getElementById(btn.getAttribute("data-target"));
            if (!input) {
                return;
            }

            var isHidden = input.type === "password";
            input.type = isHidden ? "text" : "password";

            var eyeOpen = btn.querySelector(".eye-open");
            var eyeClosed = btn.querySelector(".eye-closed");
            if (eyeOpen && eyeClosed) {
                eyeOpen.style.display = isHidden ? "none" : "block";
                eyeClosed.style.display = isHidden ? "block" : "none";
            }

            btn.setAttribute("aria-label", isHidden ? "Hide password" : "Show password");
        });
    });
}

/* ---------------------------------------------------------------------
   Directions Button (hotelDetails.jsp)
   --------------------------------------------------------------------- */
function initDirectionsButton() {
    var btn = document.getElementById("directionsBtn");
    if (!btn) {
        return;
    }

    btn.addEventListener("click", function (e) {
        var destAddress = btn.getAttribute("data-dest-address") || "";
        var fallbackUrl = btn.getAttribute("data-fallback-url") || btn.href;

        if (!navigator.geolocation) {
            return;
        }

        e.preventDefault();

        navigator.geolocation.getCurrentPosition(
            function (position) {
                var origin = position.coords.latitude + "," + position.coords.longitude;
                var destination = encodeURIComponent(destAddress + ", Pathein, Myanmar");
                var url = "https://www.google.com/maps/dir/?api=1&origin=" + origin +
                    "&destination=" + destination + "&travelmode=driving";
                window.open(url, "_blank", "noopener");
            },
            function () {
                window.open(fallbackUrl, "_blank", "noopener");
            },
            { timeout: 8000 }
        );
    });
}

/* ---------------------------------------------------------------------
   9. Star Rating Widget (hotelDetails.jsp)
   --------------------------------------------------------------------- */
function initStarRatingWidget() {
    var widget = document.getElementById("ratingWidget");
    if (!widget) {
        return;
    }

    var ctx = widget.getAttribute("data-context-path") || "";
    var hotelId = widget.getAttribute("data-hotel-id");
    var myRating = parseInt(widget.getAttribute("data-my-rating"), 10) || 0;

    var buttons = Array.prototype.slice.call(widget.querySelectorAll(".star-btn"));
    var statusEl = document.getElementById("ratingStatus");
    var confirmBtn = document.getElementById("confirmRatingBtn");
    var resetBtn = document.getElementById("cancelRatingBtn");

    var selectedValue = myRating;

    function paint(value) {
        buttons.forEach(function (btn) {
            var v = parseInt(btn.getAttribute("data-value"), 10);
            btn.classList.toggle("filled", v <= value);
        });
    }

    function setLocked(locked) {
        buttons.forEach(function (btn) { btn.disabled = locked; });
    }

    function showSelectionButtons(show) {
        if (confirmBtn) { confirmBtn.style.display = show ? "" : "none"; }
        if (resetBtn) { resetBtn.style.display = show ? "" : "none"; }
    }

    paint(myRating);
    setLocked(myRating > 0);
    showSelectionButtons(false);

    buttons.forEach(function (btn) {
        btn.addEventListener("mouseenter", function () {
            if (myRating > 0) { return; }
            paint(parseInt(btn.getAttribute("data-value"), 10));
        });
        btn.addEventListener("mouseleave", function () {
            if (myRating > 0) { return; }
            paint(selectedValue);
        });

        btn.addEventListener("click", function () {
            if (myRating > 0) { return; }

            selectedValue = parseInt(btn.getAttribute("data-value"), 10);
            paint(selectedValue);
            statusEl.textContent = selectedValue + " ကြယ် ရွေးထားပါသည် — Confirm လုပ်မှသာ Save ဖြစ်ပါမည်။";
            showSelectionButtons(true);
        });
    });

    if (resetBtn) {
        resetBtn.addEventListener("click", function () {
            if (myRating > 0) { return; }
            selectedValue = 0;
            paint(0);
            statusEl.textContent = "ကြယ်ပွင့်ကို နှိပ်ပြီး ရွေးပါ — ပြီးရင် \"Rating အတည်ပြုမည်\" ကို နှိပ်မှသာ သိမ်းဆည်းပါမည်။";
            showSelectionButtons(false);
        });
    }

    if (confirmBtn) {
        confirmBtn.addEventListener("click", function () {
            if (myRating > 0 || selectedValue === 0) { return; }

            statusEl.textContent = "သိမ်းဆည်းနေသည်...";
            confirmBtn.disabled = true;
            if (resetBtn) { resetBtn.disabled = true; }

            var body = new URLSearchParams();
            body.append("action", "rate");
            body.append("hotelId", hotelId);
            body.append("starRating", selectedValue);

            fetch(ctx + "/UserServlet", {
                method: "POST",
                headers: { "Content-Type": "application/x-www-form-urlencoded" },
                body: body.toString()
            })
                .then(function (res) { return res.json(); })
                .then(function (data) {
                    confirmBtn.disabled = false;
                    if (resetBtn) { resetBtn.disabled = false; }

                    if (data.success) {
                        myRating = selectedValue;
                        paint(myRating);
                        setLocked(true);
                        showSelectionButtons(false);
                        statusEl.textContent = "✓ သင် " + myRating + " ကြယ် ပေးပြီးပါပြီ — Rating ကို ထပ်မံ ပြင်ဆင်/ဖျက်သိမ်း၍ မရတော့ပါ။";
                    } else {
                        statusEl.textContent = "✗ Rating ပေးခြင်း မအောင်မြင်ပါ — ထပ်ကြိုးစားပါ။";
                    }
                })
                .catch(function () {
                    confirmBtn.disabled = false;
                    if (resetBtn) { resetBtn.disabled = false; }
                    statusEl.textContent = "✗ ချိတ်ဆက်မှု ပြဿနာ — Internet စစ်ဆေးပါ။";
                });
        });
    }
}

/* ---------------------------------------------------------------------
   Sticky Search Bar — Add shadow when scrolled past hero
   --------------------------------------------------------------------- */
function initStickySearch() {
    var wrapper = document.querySelector('.search-wrapper');
    if (!wrapper) return;

    var hero = document.querySelector('.hero');
    if (!hero) return;

    var header = document.querySelector('.header');
    var headerHeight = header ? header.offsetHeight : 74;

    var ticking = false;

    function checkSticky() {
        var heroBottom = hero.offsetTop + hero.offsetHeight;
        var scrollY = window.scrollY;

        if (scrollY > heroBottom - headerHeight - 20) {
            wrapper.classList.add('is-stuck');
        } else {
            wrapper.classList.remove('is-stuck');
        }
        ticking = false;
    }

    window.addEventListener('scroll', function () {
        if (!ticking) {
            window.requestAnimationFrame(function () {
                checkSticky();
            });
            ticking = true;
        }
    });

    window.addEventListener('load', checkSticky);
}

/* ---------------------------------------------------------------------
   10. Admin Dashboard — Type Filter (Hotel / Guest House)
   --------------------------------------------------------------------- */
   function initAdminTypeFilter() {
       var filterEl = document.getElementById("adminTypeFilter");
       if (!filterEl) {
           return;
       }

       var rows = document.querySelectorAll("#hotelTableBody tr[data-type]");
       var countEl = document.getElementById("tableCount");
       var emptyRow = document.getElementById("adminEmptyFilterRow");
       var headingEl = document.getElementById("tableHeading");

       filterEl.addEventListener("change", function () {
           var selectedType = filterEl.value;
           var visibleCount = 0;

           rows.forEach(function (row) {
               var visible = !selectedType || row.getAttribute("data-type") === selectedType;
               row.style.display = visible ? "" : "none";
               if (visible) { visibleCount++; }
           });

           if (countEl) {
               countEl.textContent = visibleCount + " items";
           }
           if (emptyRow) {
               emptyRow.style.display = (visibleCount === 0 && rows.length > 0) ? "" : "none";
           }
           if (headingEl) {
               headingEl.textContent = selectedType ? selectedType : "All Properties";
           }
       });
   }
   
   /* ---------------------------------------------------------------------
      Mobile Search Toggle — Icon နှိပ်မှသာ Search Form ပေါ်စေရန်
      --------------------------------------------------------------------- */
   function initSearchToggle() {
       var wrapper = document.querySelector('.search-wrapper');
       var toggleBtn = document.getElementById('searchToggleBtn');
       if (!wrapper || !toggleBtn) return;

       var icon = toggleBtn.querySelector('.search-toggle-icon');

       toggleBtn.addEventListener('click', function () {
           var isOpen = wrapper.classList.toggle('search-open');
           toggleBtn.classList.toggle('active', isOpen);
           toggleBtn.setAttribute('aria-expanded', isOpen ? 'true' : 'false');
           if (icon) {
               icon.textContent = isOpen ? '✕' : '🔍';
           }
       });
   }
   
   function initHeaderOffset() {
       var header = document.querySelector('.header');
       if (!header) return;

       function setOffset() {
           document.documentElement.style.setProperty(
               '--header-height',
               header.offsetHeight + 'px'
           );
       }

       setOffset();
       window.addEventListener('load', setOffset);
       window.addEventListener('resize', setOffset);
   }
   
   /* ---------------------------------------------------------------------
      Scroll To Top Button
      --------------------------------------------------------------------- */
   function initScrollTopButton() {
       var btn = document.getElementById('scrollTopBtn');
       if (!btn) return;

       var showThreshold = 400;
       var ticking = false;

       function checkVisibility() {
           if (window.scrollY > showThreshold) {
               btn.classList.add('visible');
           } else {
               btn.classList.remove('visible');
           }
           ticking = false;
       }

       window.addEventListener('scroll', function () {
           if (!ticking) {
               window.requestAnimationFrame(checkVisibility);
               ticking = true;
           }
       });

       btn.addEventListener('click', function () {
           window.scrollTo({ top: 0, behavior: 'smooth' });
       });

       checkVisibility();
   }