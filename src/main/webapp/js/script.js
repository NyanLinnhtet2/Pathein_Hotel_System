/* =====================================================================
   Pathein Hotel & Guest House Information System
   script.js — Consolidated JavaScript for all JSP pages
   (No inline <script> in any JSP — every page links this one file)
   ===================================================================== */

document.addEventListener("DOMContentLoaded", function () {
    initHeaderShadow();
    initAmenityFilter();
    initGalleryThumbs();
    initRatingFormGuard();
    initDeleteConfirm();
});

/* ---------------------------------------------------------------------
   1. Search Form Budget Validation (index.jsp)
   Master Prompt Requirement: Budget field ထဲ ဂဏန်းမဟုတ်တဲ့ Text ရိုက်ရင်
   Frontend (ဒီနေရာ) နှင့် Backend (UserServlet) နှစ်ဖက်လုံးက စစ်ဆေးရမယ်။
   index.jsp ရဲ့ <form onsubmit="return validateBudgetForm();"> က ဒီ
   Function ကို ခေါ်သုံးမှာ ဖြစ်ပါတယ်။
   --------------------------------------------------------------------- */
function validateBudgetForm() {
    var minPriceEl = document.getElementById("minPrice");
    var maxPriceEl = document.getElementById("maxPrice");
    var errorEl = document.getElementById("budgetErrorMsg");

    var numericPattern = /^\d*\.?\d*$/; // ဂဏန်းနှင့် ဒဿမအမှတ်သာ ခွင့်ပြု (ဗလာလည်း ခွင့်ပြု)
    var minVal = minPriceEl ? minPriceEl.value.trim() : "";
    var maxVal = maxPriceEl ? maxPriceEl.value.trim() : "";

    if (!numericPattern.test(minVal) || !numericPattern.test(maxVal)) {
        if (errorEl) {
            errorEl.textContent = "Budget တွင် ဂဏန်းများသာ ရိုက်ထည့်ပါ။";
        }
        return false; // Form submit မလုပ်စေရန် တားဆီးမယ်
    }

    if (minVal !== "" && maxVal !== "" && parseFloat(minVal) > parseFloat(maxVal)) {
        if (errorEl) {
            errorEl.textContent = "အနည်းဆုံးဈေးသည် အများဆုံးဈေးထက် ကျော်လွန်နေပါသည်။";
        }
        return false;
    }

    if (errorEl) {
        errorEl.textContent = "";
    }
    return true; // Validation ပြီးမှသာ Form ကို Submit လုပ်ခွင့်ပြုမယ်
}

/* ---------------------------------------------------------------------
   2. Amenity Filter (index.jsp) — Server ကို ထပ်မခေါ်ဘဲ Client-side
   ချက်ချင်း Filter လုပ်ပေးမယ် (Checkbox အားလုံး ✓ ထားသည့် Hotel Card
   များသာ ပြသမယ် — AND logic)
   --------------------------------------------------------------------- */
function initAmenityFilter() {
    var checkboxes = document.querySelectorAll(".amenity-pill input[type='checkbox']");
    if (checkboxes.length === 0) {
        return; // ဒီ Page မှာ Amenity Filter မရှိရင် ဘာမှ မလုပ်ဘဲ ထွက်မယ်
    }

    checkboxes.forEach(function (checkbox) {
        checkbox.addEventListener("change", applyAmenityFilter);
    });
}

function applyAmenityFilter() {
    var checkedAmenities = Array.prototype.slice
        .call(document.querySelectorAll(".amenity-pill input[type='checkbox']:checked"))
        .map(function (el) { return el.value; });

    var cards = document.querySelectorAll(".hotel-card");

    cards.forEach(function (card) {
        var matchesAll = checkedAmenities.every(function (amenity) {
            return card.getAttribute("data-" + amenity) === "true";
        });
        card.style.display = matchesAll ? "" : "none";
    });
}

/* ---------------------------------------------------------------------
   3. Gallery Thumbnail Click (hotelDetails.jsp) — Thumbnail ကို နှိပ်ရင်
   Main Image ကို အလိုအလျောက် ပြောင်းပေးမယ်
   --------------------------------------------------------------------- */
function initGalleryThumbs() {
    var thumbs = document.querySelectorAll(".gallery-thumb");
    var mainImg = document.getElementById("galleryMainImage");

    if (thumbs.length === 0 || !mainImg) {
        return;
    }

    thumbs.forEach(function (thumb) {
        thumb.addEventListener("click", function () {
            mainImg.src = thumb.src;
            thumbs.forEach(function (t) { t.classList.remove("active"); });
            thumb.classList.add("active");
        });
    });
}

/* ---------------------------------------------------------------------
   4. Rating Form Guard (hotelDetails.jsp) — Star တစ်ခုမှ မရွေးဘဲ Submit
   မလုပ်နိုင်အောင် Client-side မှာ တားဆီးမယ် (name="starRating" radio group)
   --------------------------------------------------------------------- */
function initRatingFormGuard() {
    var ratingForm = document.querySelector(".rating-form form");
    if (!ratingForm) {
        return;
    }

    ratingForm.addEventListener("submit", function (e) {
        var selected = ratingForm.querySelector("input[name='starRating']:checked");
        if (!selected) {
            e.preventDefault();
            alert("Rating ပေးရန် ကြယ်ပွင့် တစ်ခုခုကို အရင် ရွေးချယ်ပါ။");
        }
    });
}

/* ---------------------------------------------------------------------
   5. Sticky Header Shadow-on-scroll (subtle polish, both pages)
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