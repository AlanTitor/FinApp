const API_BASE = "http://localhost:8080";
const TOKEN_KEY = "finance_token";
const PROFILE_KEY = "finance_profile";

const state = {
  token: localStorage.getItem(TOKEN_KEY) || "",
  profile: (() => {
    try {
      return JSON.parse(localStorage.getItem(PROFILE_KEY) || "null");
    } catch {
      return null;
    }
  })(),
  loading: false,
  error: "",
  success: "",
  tab: "dashboard",
  userAuthMode: "register",
  auth: { name: "", phone: "" },
  accounts: [],
  transactions: [],
  categories: [],
  users: [],
  accountForm: { id: null, name: "", currency: "RUB", balance: "0" },
  categoryForm: { id: null, name: "", type: "EXPENSE" },
  transactionForm: { accountId: "", amount: "", type: "EXPENSE", description: "", categoryId: "" },
};

function api(path, { method = "GET", body, token } = {}) {
  return fetch(API_BASE + path, {
    method,
    headers: {
      "Content-Type": "application/json",
      ...(token ? { Authorization: "Bearer " + token } : {}),
    },
    body: body !== undefined ? JSON.stringify(body) : undefined,
  }).then(async (res) => {
    const text = await res.text();
    let data = null;
    try {
      data = text ? JSON.parse(text) : null;
    } catch {
      data = text;
    }
    if (!res.ok) {
      const msg =
        typeof data === "string"
          ? data
          : (data && (data.error || data.message || data.detail)) ||
            `Request failed (${res.status})`;
      throw new Error(msg);
    }
    return data;
  });
}

function money(value) {
  return new Intl.NumberFormat("ru-RU", {
    style: "currency",
    currency: "RUB",
    maximumFractionDigits: 2,
  }).format(Number(value || 0));
}

function fmtDate(value) {
  if (!value) return "—";
  const d = new Date(value);
  if (Number.isNaN(d.getTime())) return String(value);
  return new Intl.DateTimeFormat("ru-RU", {
    dateStyle: "medium",
    timeStyle: "short",
  }).format(d);
}

function escapeHtml(text) {
  return String(text ?? "")
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#39;");
}

function isAdmin() {
  return !!(
    state.profile &&
    Array.isArray(state.profile.roles) &&
    state.profile.roles.includes("ROLE_ADMIN")
  );
}

function totalBalance() {
  return state.transactions.reduce((sum, tx) => {
    const amount = Number(tx.amount || 0);
    return tx.type === "INCOME" ? sum + amount : sum - amount;
  }, 0);
}

function txTypeLabel(type) {
  return String(type || "").toUpperCase() === "EXPENSE" ? "Расход" : "Доход";
}

function txTypeSign(type) {
  return String(type || "").toUpperCase() === "EXPENSE" ? "-" : "+";
}

function categoryTypeLabel(type) {
  return String(type || "").toUpperCase() === "EXPENSE" ? "Расход" : "Доход";
}

function setError(message) {
  state.error = message || "";
  state.success = "";
  render();
}

function setSuccess(message) {
  state.success = message || "";
  state.error = "";
  render();
}

function logout() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(PROFILE_KEY);
  state.token = "";
  state.profile = null;
  state.accounts = [];
  state.transactions = [];
  state.categories = [];
  state.users = [];
  state.tab = "dashboard";
  state.error = "";
  state.success = "";
  render();
}

function setAuthField(name, value) {
  state.auth[name] = value;
}

async function handleUserAccess(e) {
  e.preventDefault();
  state.loading = true;
  render();

  try {
    const payload = { name: state.auth.name.trim(), phone: state.auth.phone.trim() };
    let data;

    if (state.userAuthMode === "register") {
      data = await api("/api/auth/register", { method: "POST", body: payload });
    } else {
      data = await api("/api/auth/auto-login", { method: "POST", body: payload });
    }

    state.token = data.token;
    state.profile = {
      token: data.token,
      name: data.name,
      phone: data.phone,
      roles: ["ROLE_USER"],
    };

    localStorage.setItem(TOKEN_KEY, data.token);
    localStorage.setItem(PROFILE_KEY, JSON.stringify(state.profile));

    state.loading = false;
    setSuccess(`Добро пожаловать, ${data.name || state.auth.name}!`);
    await loadData();
  } catch (err) {
    state.loading = false;
    setError(err.message || "Ошибка авторизации");
  }
}

async function loadData() {
  if (!state.token) return;

  state.loading = true;
  render();

  try {
    const [tx, cats] = await Promise.all([
      api("/api/transactions", { token: state.token }),
      api("/api/categories", { token: state.token }),
    ]);

    state.accounts = [];
    state.transactions = Array.isArray(tx) ? tx : [];
    state.categories = Array.isArray(cats) ? cats : [];

    if (isAdmin()) {
      try {
        const adminUsers = await api("/api/admin/users", { token: state.token });
        state.users = Array.isArray(adminUsers) ? adminUsers : [];
      } catch {
        state.users = [];
      }
    }

    state.loading = false;
    render();
  } catch (err) {
    state.loading = false;
    setError(err.message || "Не удалось загрузить данные");
  }
}

function startEditAccount(acc) {
  state.accountForm = {
    id: acc.id,
    name: acc.name || "",
    currency: acc.currency || "RUB",
    balance: String(acc.balance ?? 0),
  };
  render();
}

async function saveAccount(e) {
  e.preventDefault();
  try {
    const payload = {
      name: state.accountForm.name.trim(),
      currency: state.accountForm.currency.trim().toUpperCase(),
      balance: state.accountForm.balance === "" ? 0 : Number(state.accountForm.balance),
    };

    if (!payload.name) throw new Error("Название счета обязательно");

    if (state.accountForm.id) {
      await api(`/api/accounts/${state.accountForm.id}`, {
        method: "PUT",
        body: payload,
        token: state.token,
      });
      setSuccess("Счет обновлен");
    } else {
      await api("/api/accounts", {
        method: "POST",
        body: payload,
        token: state.token,
      });
      setSuccess("Счет создан");
    }

    state.accountForm = { id: null, name: "", currency: "RUB", balance: "0" };
    await loadData();
  } catch (err) {
    setError(err.message || "Не удалось сохранить счет");
  }
}

async function deleteAccount(id) {
  if (!confirm("Удалить счет?")) return;
  try {
    await api(`/api/accounts/${id}`, { method: "DELETE", token: state.token });
    await loadData();
  } catch (err) {
    setError(err.message || "Не удалось удалить счет");
  }
}

function startEditCategory(cat) {
  state.categoryForm = {
    id: cat.id,
    name: cat.name || "",
    type: cat.type || "EXPENSE",
  };
  state.tab = "categories";
  render();
}

async function saveCategory(e) {
  e.preventDefault();
  try {
    const payload = {
      name: state.categoryForm.name.trim(),
      type: state.categoryForm.type,
    };

    if (!payload.name) throw new Error("Название категории обязательно");

    if (state.categoryForm.id) {
      await api(`/api/categories/${state.categoryForm.id}`, {
        method: "PUT",
        body: payload,
        token: state.token,
      });
      setSuccess("Категория обновлена");
    } else {
      await api("/api/categories", {
        method: "POST",
        body: payload,
        token: state.token,
      });
      setSuccess("Категория создана");
    }

    state.categoryForm = { id: null, name: "", type: "EXPENSE" };
    await loadData();
  } catch (err) {
    setError(err.message || "Не удалось сохранить категорию");
  }
}

async function deleteCategory(id) {
  if (!confirm("Удалить категорию?")) return;
  try {
    await api(`/api/categories/${id}`, { method: "DELETE", token: state.token });
    await loadData();
  } catch (err) {
    setError(err.message || "Не удалось удалить категорию");
  }
}

function changeTransactionType(type) {
  state.transactionForm.type = type;
  render();
}

function changeTransactionCategory(categoryId) {
  state.transactionForm.categoryId = categoryId;
  if (categoryId) {
    const category = state.categories.find(c => String(c.id) === String(categoryId));
    if (category && category.type) {
      state.transactionForm.type = category.type;
    }
  }
  render();
}

async function saveTransaction(e) {
  e.preventDefault();
  try {
    const payload = {
      accountId: null,
      amount: state.transactionForm.amount === "" ? null : Number(state.transactionForm.amount),
      type: state.transactionForm.type,
      description: state.transactionForm.description.trim(),
      categoryId: state.transactionForm.categoryId ? Number(state.transactionForm.categoryId) : null,
    };
    if (!payload.amount || payload.amount <= 0) throw new Error("Сумма должна быть больше 0");

    await api("/api/transactions", {
      method: "POST",
      body: payload,
      token: state.token,
    });

    state.transactionForm = {
      accountId: "",
      amount: "",
      type: "EXPENSE",
      description: "",
      categoryId: "",
    };

    setSuccess("Транзакция добавлена");
    await loadData();
  } catch (err) {
    setError(err.message || "Не удалось сохранить транзакцию");
  }
}

async function deleteTransaction(id) {
  if (!confirm("Удалить транзакцию? Баланс будет пересчитан.")) return;
  try {
    await api(`/api/transactions/${id}`, { method: "DELETE", token: state.token });
    await loadData();
  } catch (err) {
    setError(err.message || "Не удалось удалить транзакцию");
  }
}

function setUserAuthMode(mode) {
  state.userAuthMode = mode;
  render();
}

function updateAuthUI() {
  document.getElementById('register-btn').classList.toggle('active', state.userAuthMode === 'register');
  document.getElementById('login-btn').classList.toggle('active', state.userAuthMode === 'login');
  document.getElementById('name-input').value = state.auth.name;
  document.getElementById('phone-input').value = state.auth.phone;
  document.getElementById('submit-btn').textContent = state.loading ? "Обработка..." : state.userAuthMode === "register" ? "Зарегистрироваться" : "Войти";
  document.getElementById('hint').textContent = state.userAuthMode === "register" ? "Если имя уже зарегистрировано, будет ошибка." : "Введите имя и телефон для входа.";
}

function renderDashboardCards() {
  const cards = [
    ["Баланс", money(totalBalance())],
    ["Транзакции", state.transactions.length],
    ["Категории", state.categories.length],
  ];

  return cards
    .map(
      ([label, value]) => `
        <div class="card card-pad">
          <div class="muted" style="font-size:13px; margin-bottom:10px;">${label}</div>
          <div style="font-size:24px; font-weight:bold; ${label === "Баланс" ? `color: ${totalBalance() >= 0 ? "#4CAF50" : "#F44336"};` : ""}">${value}</div>
        </div>
      `
    )
    .join("");
}

function renderAlert() {
  let out = "";
  if (state.error) out += `<div class="status error">${escapeHtml(state.error)}</div>`;
  if (state.success) out += `<div class="status success">${escapeHtml(state.success)}</div>`;
  return out;
}

function renderTopbar() {
  const adminTab = isAdmin()
    ? `<button class="tab-btn ${state.tab === "admin" ? "active" : ""}" onclick="switchTab('admin')">Пользователи</button>`
    : "";

  return `
    <div class="topbar">
      <div class="container">
        <div class="between wrap">
          <div class="brand">
            <div class="brand-badge">💸</div>
            <div>
              <h1 class="title" style="font-size:22px; margin:0;">Finance Control</h1>
              <p class="subtitle mb-0">${escapeHtml(state.profile.name)} · ${escapeHtml(state.profile.phone)} ${isAdmin() ? "· ADMIN" : "· USER"}</p>
            </div>
          </div>
          <div class="actions">
            <button class="btn small" onclick="loadData()">Обновить</button>
            <button class="btn small" onclick="logout()">Выход</button>
          </div>
        </div>

        <div style="height:14px;"></div>

        <div class="tabs">
          <button class="tab-btn ${state.tab === "dashboard" ? "active" : ""}" onclick="switchTab('dashboard')">Главная</button>          
          <button class="tab-btn ${state.tab === "transactions" ? "active" : ""}" onclick="switchTab('transactions')">Транзакции</button>
          <button class="tab-btn ${state.tab === "categories" ? "active" : ""}" onclick="switchTab('categories')">Категории</button>
          ${adminTab}
        </div>
      </div>
    </div>
  `;
}

function renderMain() {
  const dashboard = `
    <div class="grid grid-4">${renderDashboardCards()}</div>
    <div class="grid grid-2" style="margin-top:18px;">
      <div class="card card-pad">
        <h2 class="section-title">Последние операции</h2>
        <div class="list" style="max-height: 480px; overflow:auto; padding-right:4px;">
          ${
            state.transactions
              .slice()
              .reverse()
              .slice(0, 8)
              .map(
                (tx) => `
                  <div class="item">
                    <div style="min-width:0;">
                      <h4 style="overflow:hidden; text-overflow:ellipsis; white-space:nowrap;">${escapeHtml(tx.description || "Без описания")}</h4>
                      <p>${escapeHtml(fmtDate(tx.date))}</p>
                      <p>${escapeHtml((tx.account && tx.account.name) || tx.accountName || "Без счета")} · ${escapeHtml((tx.category && tx.category.name) || tx.categoryName || "Без категории")}</p>
                    </div>
                    <strong class="amount ${String(tx.type || "").toUpperCase() === "EXPENSE" ? "expense" : "income"}">
                      ${txTypeSign(tx.type)}${money(tx.amount)}
                    </strong>
                  </div>
                `
              )
              .join("") || '<div class="muted">Транзакций пока нет</div>'
          }
        </div>
      </div>
    </div>
  `;

  const accounts = `
    <div class="grid grid-2">
      <form class="card card-pad stack" onsubmit="saveAccount(event)">
        <h2 class="section-title">${state.accountForm.id ? "Редактировать счет" : "Новый счет"}</h2>
        <div>
          <label>Название</label>
          <input placeholder="Основной счет" value="${escapeHtml(state.accountForm.name)}" oninput="state.accountForm.name=this.value" />
        </div>
        <div class="grid grid-2 compact">
          <div>
            <label>Валюта</label>
            <input placeholder="RUB" value="${escapeHtml(state.accountForm.currency)}" oninput="state.accountForm.currency=this.value" />
          </div>
          <div>
            <label>Баланс</label>
            <input type="number" step="0.01" value="${escapeHtml(state.accountForm.balance)}" oninput="state.accountForm.balance=this.value" />
          </div>
        </div>
        <div class="actions">
          <button class="btn primary" type="submit">${state.accountForm.id ? "Сохранить" : "Создать"}</button>
          <button class="btn" type="button" onclick="state.accountForm={id:null,name:'',currency:'RUB',balance:'0'}; render()">Сбросить</button>
        </div>
      </form>

      <div class="card card-pad">
        <h2 class="section-title">Список счетов</h2>
        <div class="list">
          ${
            state.accounts
              .map(
                (a) => `
                  <div class="item">
                    <div>
                      <h4>${escapeHtml(a.name)}</h4>
                      <p>${escapeHtml(a.currency || "")} · ${money(a.balance)}</p>
                    </div>
                    <div class="actions">
                      <button class="btn small" onclick='startEditAccount(${JSON.stringify(a).replace(/'/g, "&#39;")})'>Изм.</button>
                      <button class="btn small danger" onclick="deleteAccount(${a.id})">Удалить</button>
                    </div>
                  </div>
                `
              )
              .join("") || '<div class="muted">Пусто</div>'
          }
        </div>
      </div>
    </div>
  `;

  const tx = `
    <div class="grid grid-2">
      <form class="card card-pad stack" onsubmit="saveTransaction(event)">
        <h2 class="section-title">Новая транзакция</h2>



        <div class="grid grid-2 compact">
          <div>
            <label>Сумма</label>
            <input type="number" step="0.01" placeholder="1000" value="${escapeHtml(state.transactionForm.amount)}" oninput="state.transactionForm.amount=this.value" />
          </div>
          <div>
            <label>Тип</label>
            ${(() => {
              const category = state.categories.find(c => String(c.id) === String(state.transactionForm.categoryId));
              if (category && category.type) {
                return `
                <div style="padding: 10px; border-radius: 8px; background: #f4f4f4; color: #555; border: 1px solid #ddd; min-height: 46px; display: flex; align-items: center;">
                  ${category.type === "EXPENSE" ? "Расход" : "Доход"} (определено категорией)
                </div>`;
              }
              return `
                <select onchange="changeTransactionType(this.value)">
                  <option value="EXPENSE" ${state.transactionForm.type === "EXPENSE" ? "selected" : ""}>Расход</option>
                  <option value="INCOME" ${state.transactionForm.type === "INCOME" ? "selected" : ""}>Доход</option>
                </select>`;
            })()}
          </div>
        </div>

        <div>
          <label>Категория</label>
          <select onchange="changeTransactionCategory(this.value)">
            <option value="">Без категории</option>
            ${state.categories
              .map(
                (c) =>
                  `<option value="${c.id}" ${String(state.transactionForm.categoryId) === String(c.id) ? "selected" : ""}>${escapeHtml(c.name)} (${categoryTypeLabel(c.type)})</option>`
              )
              .join("")}
          </select>
        </div>

        <div>
          <label>Описание</label>
          <textarea rows="4" placeholder="Описание операции" oninput="state.transactionForm.description=this.value">${escapeHtml(state.transactionForm.description)}</textarea>
        </div>

        <button class="btn primary" type="submit">Добавить</button>
      </form>

      <div class="card card-pad">
        <h2 class="section-title">История транзакций</h2>
        <div class="list" style="max-height: 560px; overflow:auto; padding-right:4px;">
          ${
            state.transactions
              .slice()
              .reverse()
              .map(
                (tx) => `
                  <div class="item">
                    <div style="min-width:0;">
                      <h4>${escapeHtml(tx.description || "Без описания")}</h4>
                      <p>${escapeHtml(fmtDate(tx.date))} · ${escapeHtml((tx.account && tx.account.name) || tx.accountName || "Без счета")} · ${escapeHtml((tx.category && tx.category.name) || tx.categoryName || "Без категории")}</p>
                    </div>
                    <div style="text-align:right;">
                      <strong class="amount ${String(tx.type || "").toUpperCase() === "EXPENSE" ? "expense" : "income"}">
                        ${txTypeSign(tx.type)}${money(tx.amount)}
                      </strong>
                      <div style="height:8px"></div>
                      <div class="actions" style="justify-content:flex-end;">
                        <button class="btn small danger" onclick="deleteTransaction(${tx.id})">Удалить</button>
                      </div>
                    </div>
                  </div>
                `
              )
              .join("") || '<div class="muted">Пока нет операций</div>'
          }
        </div>
      </div>
    </div>
  `;

  const categories = `
    <div class="grid grid-2">
      <form class="card card-pad stack" onsubmit="saveCategory(event)">
        <h2 class="section-title">${state.categoryForm.id ? "Редактировать категорию" : "Новая категория"}</h2>
        <div>
          <label>Название</label>
          <input placeholder="Продукты" value="${escapeHtml(state.categoryForm.name)}" oninput="state.categoryForm.name=this.value" />
        </div>
        <div>
          <label>Тип</label>
          <select onchange="state.categoryForm.type=this.value">
            <option value="EXPENSE" ${state.categoryForm.type === "EXPENSE" ? "selected" : ""}>Расход</option>
            <option value="INCOME" ${state.categoryForm.type === "INCOME" ? "selected" : ""}>Доход</option>
          </select>
        </div>
        <div class="actions">
          <button class="btn primary" type="submit">${state.categoryForm.id ? "Сохранить" : "Создать"}</button>
          <button class="btn" type="button" onclick="state.categoryForm={id:null,name:'',type:'EXPENSE'}; render()">Сбросить</button>
        </div>
      </form>

      <div class="card card-pad">
        <h2 class="section-title">Категории</h2>
        <div class="list">
          ${
            state.categories
              .map(
                (c) => `
                  <div class="item">
                    <div>
                      <h4>${escapeHtml(c.name)}</h4>
                      <p>${categoryTypeLabel(c.type)}</p>
                    </div>
                    <div class="actions">
                      <button class="btn small" onclick='startEditCategory(${JSON.stringify(c).replace(/'/g, "&#39;")})'>Изм.</button>
                      <button class="btn small danger" onclick="deleteCategory(${c.id})">Удалить</button>
                    </div>
                  </div>
                `
              )
              .join("") || '<div class="muted">Пусто</div>'
          }
        </div>
      </div>
    </div>
  `;

  const admin = `
    <div class="card card-pad">
      <div class="between wrap" style="margin-bottom:16px;">
        <h2 class="section-title mb-0">Пользователи</h2>
        <span class="badge">${state.users.length} записей</span>
      </div>
      <div class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Имя</th>
              <th>Телефон</th>
              <th>Роли</th>
              <th>Создан</th>
            </tr>
          </thead>
          <tbody>
            ${
              state.users
                .map(
                  (u) => `
                    <tr>
                      <td>${escapeHtml(u.id)}</td>
                      <td>${escapeHtml(u.name || u.fullName || "—")}</td>
                      <td>${escapeHtml(u.phone || u.username || "—")}</td>
                      <td>${Array.isArray(u.roles) ? escapeHtml(u.roles.join(", ")) : "—"}</td>
                      <td>${escapeHtml(fmtDate(u.createdAt))}</td>
                    </tr>
                  `
                )
                .join("") || `<tr><td colspan="5" class="muted">Нет данных</td></tr>`
            }
          </tbody>
        </table>
      </div>
    </div>
  `;

  let content = dashboard;
  if (state.tab === "transactions") content = tx;
  if (state.tab === "categories") content = categories;
  if (state.tab === "admin" && isAdmin()) content = admin;

  return `
    ${renderAlert()}
    ${renderTopbar()}
    <div class="container" style="padding-top: 24px; padding-bottom: 32px;">
      ${content}
    </div>
  `;
}

function render() {
  if (!state.token) {
    document.getElementById('auth-container').style.display = 'block';
    document.getElementById('app').innerHTML = '';
    updateAuthUI();
  } else {
    document.getElementById('auth-container').style.display = 'none';
    document.getElementById('app').innerHTML = renderMain();
  }
}

function switchTab(tab) {
  state.tab = tab;
  render();
}

window.handleUserAccess = handleUserAccess;
window.loadData = loadData;
window.logout = logout;
window.switchTab = switchTab;
window.setAuthField = setAuthField;
window.saveAccount = saveAccount;
window.deleteAccount = deleteAccount;
window.saveCategory = saveCategory;
window.deleteCategory = deleteCategory;
window.saveTransaction = saveTransaction;
window.deleteTransaction = deleteTransaction;
window.startEditAccount = startEditAccount;
window.startEditCategory = startEditCategory;
window.render = render;

document.addEventListener('DOMContentLoaded', () => {
  render();
  if (state.token && state.profile) {
    loadData();
  }
});