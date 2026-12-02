
const $ = (id) => document.getElementById(id);

const fields = [
  "title", "fullName", "email", "phone",
  "summary", "skills", "experience", "education"
];

let activeId = null;
let debounceTimer;

function value(id) {
  return $(id).value.trim();
}

function updatePreview() {
  $("pName").textContent = value("fullName") || "СІЗДІҢ АТЫ-ЖӨНІҢІЗ";
  $("pRole").textContent = value("jobTitle") || "КӘСІБИ МАМАНДЫҒЫҢЫЗ";

  $("pContact").textContent =
    [value("email"), value("phone")].filter(Boolean).join(" · ") ||
    "email@example.com · +7 700 000 00 00";

  $("pSummary").textContent =
    value("summary") ||
    "Бұл жерде өзіңіз туралы қысқаша ақпарат көрсетіледі. Өзіңізді таныстырып, кәсіби артықшылықтарыңызды жазыңыз.";

  $("pExperience").textContent =
    value("experience") ||
    "Жұмыс тәжірибеңізді, міндеттеріңіз бен жетістіктеріңізді енгізіңіз.";

  $("pEducation").textContent =
    value("education") ||
    "Біліміңіз туралы ақпаратты енгізіңіз.";

  const skills = value("skills")
    .split(",")
    .map(s => s.trim())
    .filter(Boolean);

  $("pSkills").replaceChildren(
    ...(skills.length ? skills : ["Сіздің дағдыларыңыз"]).map(skill => {
      const span = document.createElement("span");
      span.textContent = skill;
      return span;
    })
  );

  $("resumePreview").classList.toggle(
    "classic-theme",
    value("template") === "classic"
  );

  document.querySelectorAll(".template-card").forEach(card => {
    card.classList.toggle(
      "selected",
      card.dataset.template === value("template")
    );
  });
}

function notify(message) {
  $("toast").textContent = message;
  $("toast").classList.add("show");

  setTimeout(() => $("toast").classList.remove("show"), 2600);
}

function payload() {
  return {
    title: value("title") || "Менің түйіндемем",
    fullName: value("fullName"),
    email: value("email"),
    phone: value("phone"),
    summary: value("summary"),
    skills: value("skills"),
    experience: value("experience"),
    education: value("education"),
    template: value("template")
  };
}

async function saveResume(event) {
  if (event) event.preventDefault();

  const data = payload();

  if (!data.fullName || !data.email) {
    notify("Аты-жөніңіз бен электрондық поштаңызды енгізіңіз.");
    return;
  }

  $("saveBtn").disabled = true;
  $("saveStatus").textContent = "Сақталуда...";

  try {
    const response = await fetch(
      activeId ? `/api/resumes/${activeId}` : "/api/resumes",
      {
        method: activeId ? "PUT" : "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(data)
      }
    );

    if (!response.ok) {
      throw new Error("Түйіндемені сақтау мүмкін болмады.");
    }

    const saved = await response.json();
    activeId = saved.id;

    $("saveStatus").textContent = "✓ Сақталды";
    notify("Түйіндемеңіз сәтті сақталды!");

    await loadResumes();

  } catch (error) {
    $("saveStatus").textContent = "Сақтау қатесі";
    notify("Сервермен байланыс жоқ. Spring Boot қосымшасын іске қосыңыз.");
  } finally {
    $("saveBtn").disabled = false;
  }
}

async function loadResumes() {
  const list = $("savedResumes");
  if (!list) return;

  try {
    const response = await fetch("/api/resumes");
    if (!response.ok) throw new Error("Түйіндемелерді жүктеу мүмкін болмады.");

    const items = await response.json();
    list.replaceChildren();

    if (!items.length) {
      list.textContent = "Әзірге сақталған түйіндеме жоқ.";
    }

    items.forEach(item => {
      const card = document.createElement("div");
      card.className = "saved-resume-card";

      const info = document.createElement("div");
      const heading = document.createElement("h3");
      heading.textContent = item.title || "Атаусыз түйіндеме";

      const details = document.createElement("p");
      details.textContent = [item.fullName, item.email].filter(Boolean).join(" · ");

      info.append(heading, details);

      const openButton = document.createElement("button");
      openButton.type = "button";
      openButton.textContent = "Ашу";
      openButton.addEventListener("click", () => {
        $("title").value = item.title || "";
        $("fullName").value = item.fullName || "";
        $("email").value = item.email || "";
        $("phone").value = item.phone || "";
        $("summary").value = item.summary || "";
        $("experience").value = item.experience || "";
        $("education").value = item.education || "";
        $("skills").value = item.skills || "";
        $("template").value = item.template || "modern";
        activeId = item.id;
        updatePreview();
        document.querySelector("#builder").scrollIntoView({ behavior: "smooth" });
      });

      const deleteButton = document.createElement("button");
      deleteButton.type = "button";
      deleteButton.textContent = "Жою";
      deleteButton.addEventListener("click", async () => {
        if (!confirm("Осы түйіндемені жоясыз ба?")) return;

        try {
          const result = await fetch(`/api/resumes/${item.id}`, {
            method: "DELETE"
          });

          if (!result.ok) throw new Error("Жою сәтсіз аяқталды.");

          if (activeId === item.id) clearForm();
          await loadResumes();
          notify("Түйіндеме жойылды.");
        } catch (error) {
          notify(error.message);
        }
      });

      card.append(info, openButton, deleteButton);
      list.append(card);
    });

    $("saveStatus").textContent = items.length
      ? `Сақталған түйіндемелер саны: ${items.length}`
      : "Әзірге сақталған түйіндеме жоқ.";
  } catch (error) {
    list.textContent = "Түйіндемелерді жүктеу кезінде қате пайда болды.";
    console.error(error);
  }
}
function clearForm() {
  $("resumeForm").reset();
  activeId = null;
  $("saveStatus").textContent = "";
  updatePreview();
}

function newResume() {
  clearForm();
  $("title").focus();
  document.querySelector("#builder").scrollIntoView({
    behavior: "smooth"
  });
}

fields.concat(["jobTitle", "template"]).forEach(id => {
  $(id).addEventListener("input", () => {
    updatePreview();

    if (id !== "template") {
      clearTimeout(debounceTimer);
    }
  });
});

$("resumeForm").addEventListener("submit", saveResume);
$("clearBtn").addEventListener("click", clearForm);

$("printBtn").addEventListener("click", () => window.print());

["newResumeTop", "startNow", "ctaStart"].forEach(id => {
  $(id)?.addEventListener("click", newResume);
});

document.querySelectorAll(".template-card").forEach(card => {
  card.addEventListener("click", () => {
    $("template").value = card.dataset.template;
    updatePreview();

    document.querySelector("#builder").scrollIntoView({
      behavior: "smooth"
    });
  });
});

$("mobileMenu").addEventListener("click", () => {
  document.querySelector("#builder").scrollIntoView({
    behavior: "smooth"
  });
});

updatePreview();
loadResumes();

let authMode = "register";

function setAuthMode(mode) {
  authMode = mode;

  $("authTitle").textContent =
    mode === "register" ? "Тіркелу" : "Қош келдіңіз!";

  $("authHint").textContent =
    mode === "register"
      ? "Түйіндемелеріңізді сақтап, мансап жолыңызды басқарыңыз."
      : "Түйіндеме жасауды жалғастыру үшін жүйеге кіріңіз.";

  $("authNameLabel").hidden = mode !== "register";
  $("authRoleLabel").hidden = mode !== "register";
  $("authName").required = mode === "register";

  $("authSubmit").textContent =
    mode === "register" ? "Аккаунт жасау →" : "Кіру →";

  $("authSwitch").textContent =
    mode === "register"
      ? "Аккаунтыңыз бар ма? Жүйеге кіріңіз"
      : "Жаңа қолданушысыз ба? Тіркеліңіз";

  $("authMessage").textContent = "";
}

$("authOpen").addEventListener("click", () => {
  setAuthMode("register");
  $("authDialog").showModal();
});

$("authClose").addEventListener("click", () => {
  $("authDialog").close();
});

$("authSwitch").addEventListener("click", () => {
  setAuthMode(authMode === "register" ? "login" : "register");
});

$("authForm").addEventListener("submit", async (event) => {
  event.preventDefault();

  const body = authMode === "register"
    ? {
        fullName: value("authName"),
        email: value("authEmail"),
        password: value("authPassword"),
        role: value("authRole")
      }
    : {
        email: value("authEmail"),
        password: value("authPassword")
      };

  try {
    const response = await fetch("/api/auth/" + authMode, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(body)
    });

    const data = await response.json();

    if (!response.ok) {
      throw new Error(
        authMode === "register"
          ? "Тіркелу сәтсіз аяқталды. Мәліметтерді тексеріңіз."
          : "Кіру мүмкін болмады. Email мен құпиясөзді тексеріңіз."
      );
    }

    $("authMessage").textContent =
      "✓ Қош келдіңіз, " + data.fullName + " (" +
      (data.role === "EMPLOYER" ? "Жұмыс беруші" : "Үміткер") + ")";

    $("authOpen").textContent = data.fullName.split(" ")[0];

    setTimeout(() => $("authDialog").close(), 900);

    notify("Жүйеге сәтті кірдіңіз!");

    await loadResumes();

  } catch (error) {
    $("authMessage").textContent =
      error.message || "Қате орын алды. Қайталап көріңіз.";
  }
});
