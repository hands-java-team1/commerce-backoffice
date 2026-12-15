"use strict";
const $ = (id) => document.getElementById(id),
  main = $("main"),
  dialog = $("dialog");
const labels = {
  ACTIVE: "활성",
  INACTIVE: "비활성",
  SUSPENDED: "정지",
  PENDING: "승인대기",
  REJECTED: "거부",
  SUPER: "슈퍼 관리자",
  OPERATION: "운영 관리자",
  CS: "CS 관리자",
  ON_SALE: "판매중",
  SOLD_OUT: "품절",
  DISCONTINUED: "단종",
  PREPARING: "준비중",
  SHIPPING: "배송중",
  DELIVERED: "배송완료",
  CANCELLED: "취소됨",
  ELECTRONICS: "전자기기",
  FASHION: "패션/의류",
  FOOD: "식품",
};
const roles = ["SUPER", "OPERATION", "CS"],
  adminStatuses = ["PENDING", "ACTIVE", "INACTIVE", "SUSPENDED", "REJECTED"],
  customerStatuses = ["ACTIVE", "INACTIVE", "SUSPENDED"],
  productStatuses = ["ON_SALE", "SOLD_OUT", "DISCONTINUED"],
  orderStatuses = ["PREPARING", "SHIPPING", "DELIVERED", "CANCELLED"],
  categories = ["ELECTRONICS", "FASHION", "FOOD"];
const routes = {
  admins: ["♙", "관리자 관리"],
  customers: ["♧", "고객 관리"],
  products: ["□", "상품 관리"],
  orders: ["▤", "주문 관리"],
  reviews: ["★", "리뷰 관리"],
  profile: ["◉", "내 프로필"],
};
const cfg = {
  admins: {
    title: "관리자 관리",
    desc: "관리자 계정, 가입 승인, 역할과 상태를 관리합니다.",
    id: "id",
    list: "admins",
    create: "관리자 가입 신청",
    status: adminStatuses,
    sort: [
      ["createdAt", "가입일"],
      ["name", "이름"],
      ["email", "이메일"],
      ["role", "역할"],
      ["status", "상태"],
      ["approvedAt", "승인일"],
    ],
    cols: [
      ["id", "ID"],
      ["name", "이름"],
      ["email", "이메일"],
      ["phone", "전화번호"],
      ["role", "역할"],
      ["status", "상태"],
      ["createdAt", "가입일"],
    ],
  },
  customers: {
    title: "고객 관리",
    desc: "고객 정보와 이용 상태를 조회하고 관리합니다.",
    id: "id",
    list: "customers",
    create: "고객 등록",
    status: customerStatuses,
    sort: [
      ["customerName", "고객명"],
      ["email", "이메일"],
      ["createdAt", "가입일"],
    ],
    cols: [
      ["id", "ID"],
      ["customerName", "고객명"],
      ["email", "이메일"],
      ["phoneNumber", "전화번호"],
      ["status", "상태"],
      ["totalOrders", "총 주문 수"],
      ["totalPrice", "총 구매 금액"],
      ["createdAt", "등록일"],
    ],
  },
  products: {
    title: "상품 관리",
    desc: "상품 정보, 판매 상태 및 재고를 관리합니다.",
    id: "id",
    create: "상품 등록",
    status: productStatuses,
    sort: [
      ["createdAt", "등록일"],
      ["name", "상품명"],
      ["price", "가격"],
      ["stock", "재고"],
    ],
    cols: [
      ["id", "ID"],
      ["name", "상품명"],
      ["category", "카테고리"],
      ["price", "가격"],
      ["stock", "재고"],
      ["status", "상태"],
      ["adminName", "등록 관리자"],
      ["createdAt", "등록일"],
    ],
  },
  orders: {
    title: "주문 관리",
    desc: "CS 대리 주문 등록부터 배송 상태 변경 및 취소까지 관리합니다.",
    id: "orderId",
    create: "CS 주문 생성",
    status: orderStatuses,
    sort: [
      ["createdAt", "주문일"],
      ["orderQuantity", "수량"],
      ["totalPrice", "금액"],
    ],
    cols: [
      ["orderId", "ID"],
      ["orderNumber", "주문번호"],
      ["customerName", "고객명"],
      ["productName", "상품명"],
      ["orderQuantity", "수량"],
      ["totalPrice", "총금액"],
      ["orderStatus", "상태"],
      ["adminName", "등록 관리자"],
      ["createdAt", "주문일"],
    ],
  },
  reviews: {
    title: "리뷰 관리",
    desc: "주문에 연결된 고객 리뷰를 등록하고 조회·삭제합니다.",
    id: "id",
    create: "리뷰 등록",
    sort: [
      ["createdAt", "등록일"],
      ["rating", "평점"],
      ["id", "리뷰 ID"],
    ],
    cols: [
      ["id", "ID"],
      ["orderNumber", "주문번호"],
      ["customerName", "고객명"],
      ["productName", "상품명"],
      ["rating", "평점"],
      ["content", "리뷰 내용"],
      ["createdAt", "등록일"],
    ],
  },
};
let me = null,
  current = "admins",
  epoch = 0,
  toastTimer,
  signupMode = false,
  listSeq = 0,
  detailSeq = 0;
function el(tag, attrs = {}, ...children) {
  const n = document.createElement(tag);
  for (const [k, v] of Object.entries(attrs)) {
    if (v === undefined || v === null) continue;
    if (k === "class") n.className = v;
    else if (k === "text") n.textContent = v;
    else if (k.startsWith("on") && typeof v === "function")
      n.addEventListener(k.slice(2), v);
    else if (k === "checked" || k === "disabled" || k === "required")
      n[k] = Boolean(v);
    else n.setAttribute(k, String(v));
  }
  for (const c of children.flat()) {
    if (c !== null && c !== undefined)
      n.append(c instanceof Node ? c : document.createTextNode(String(c)));
  }
  return n;
}
function button(t, fn, style = "") {
  return el(
    "button",
    { type: "button", class: "btn " + style, onclick: fn },
    t,
  );
}
function notify(message, error = false) {
  clearTimeout(toastTimer);
  $("toast").className = "toast" + (error ? " error" : "");
  $("toast").textContent = message;
  $("toast").hidden = false;
  toastTimer = setTimeout(() => ($("toast").hidden = true), 4500);
}
const fieldLabels = {
  name: "이름",
  customerName: "고객명",
  email: "이메일",
  phone: "전화번호",
  phoneNumber: "전화번호",
  password: "비밀번호",
  currentPassword: "현재 비밀번호",
  newPassword: "새 비밀번호",
  role: "역할",
  status: "상태",
  category: "카테고리",
  price: "가격",
  stock: "재고",
  customerId: "고객 ID",
  productId: "상품 ID",
  orderQuantity: "주문 수량",
  rejectReason: "거절 사유",
  cancelReason: "취소 사유",
};

function responseMessage(payload, status) {
  const message = payload?.message || "요청 실패 (HTTP " + status + ")";
  const details = payload?.data;
  if (!details || Array.isArray(details) || typeof details !== "object")
    return message;
  const lines = Object.entries(details)
    .filter(([, value]) => typeof value === "string")
    .map(([key, value]) => (fieldLabels[key] || key) + " · " + value);
  return [message, ...lines].join("\n");
}

async function api(path, method = "GET", body, query) {
  const params = new URLSearchParams();
  for (const [key, value] of Object.entries(query || {})) {
    if (value !== "" && value != null) params.set(key, String(value));
  }
  const url = params.size ? path + "?" + params : path;
  const headers = { Accept: "application/json" };
  const options = { method, headers, credentials: "same-origin" };
  if (body !== undefined) {
    headers["Content-Type"] = "application/json";
    options.body = JSON.stringify(body);
  }
  let response;
  try {
    response = await fetch(url, options);
  } catch {
    throw new Error(
      "서버에 연결할 수 없습니다. Spring Boot 실행 상태를 확인하세요.",
    );
  }
  const reviewDetail = /^\/reviews\/\d+$/.test(path);
  if (reviewDetail && method === "DELETE" && response.status === 204) {
    return null;
  }
  const envelope = await response.json().catch(() => null);
  if (!response.ok) {
    if (response.status === 401 && me) {
      showAuth();
      notify("로그인이 만료되었습니다. 다시 로그인해 주세요.", true);
    }
    const error = new Error(responseMessage(envelope, response.status));
    error.status = response.status;
    throw error;
  }
  if (method === "PUT" && path === "/reviews") {
    if (response.status !== 201 || !Number.isInteger(envelope?.id)) {
      throw new Error("리뷰 등록 응답 형식을 확인하세요.");
    }
    return envelope;
  }
  if (method === "GET" && (path === "/reviews" || reviewDetail)) {
    const valid = reviewDetail
      ? typeof envelope?.content === "string"
      : Array.isArray(envelope?.content);
    if (!valid) throw new Error("리뷰 API 응답 형식을 확인하세요.");
    return envelope;
  }
  if (
    !envelope ||
    envelope.status !== response.status ||
    typeof envelope.message !== "string" ||
    !Object.hasOwn(envelope, "data")
  ) {
    throw new Error("공통 API 응답 형식을 확인하세요.");
  }
  return envelope.data;
}
const choice = (values) => values.map((v) => [v, labels[v] || v]);
function field(spec, value = "") {
  const [name, title, type = "text", options = [], extra = {}] = spec;
  let input;
  if (type === "select") {
    input = el("select", { name, required: extra.required !== false });
    for (const [v, t] of options) input.append(el("option", { value: v }, t));
    input.value =
      value !== "" && value != null
        ? String(value)
        : String(options[0]?.[0] ?? "");
  } else if (type === "textarea") {
    input = el("textarea", {
      name,
      required: extra.required !== false,
      placeholder: extra.placeholder || "",
    });
    input.value = value ?? "";
  } else {
    input = el("input", {
      name,
      type,
      required: extra.required !== false,
      ...extra,
    });
    input.value = value ?? "";
  }
  return el("label", { class: "field" }, el("span", {}, title), input);
}
function dataFrom(form, specs) {
  const d = {};
  for (const [key, , type] of specs) {
    const value = form.elements[key].value;
    d[key] = type === "number" ? Number(value) : value.trim();
    if (type === "password") d[key] = value;
  }
  return d;
}
function makeForm(specs, values, submitText, handler) {
  const form = el("form", { class: "dialog-form" });
  specs.forEach((s) => form.append(field(s, values?.[s[0]] ?? "")));
  const error = el("div", {
    class: "inline-error",
    role: "alert",
    hidden: true,
  });
  const submit = el(
    "button",
    { type: "submit", class: "btn primary" },
    submitText,
  );
  form.append(error, el("div", { class: "form-actions" }, submit));
  form.addEventListener("submit", async (e) => {
    e.preventDefault();
    if (submit.disabled) return;
    error.hidden = true;
    submit.disabled = true;
    try {
      await handler(dataFrom(form, specs));
    } catch (e) {
      error.textContent = e.message;
      error.hidden = false;
    } finally {
      submit.disabled = false;
    }
  });
  return form;
}
function showAuth() {
  epoch++;
  listSeq++;
  me = null;
  if (dialog.open) dialog.close();
  $("app").hidden = true;
  $("auth").hidden = false;
  signupMode = false;
  renderAuth();
}
const authSpecs = [
  ["email", "이메일", "email"],
  ["password", "비밀번호", "password"],
];
const adminFields = [
  ["name", "이름"],
  ["email", "이메일", "email"],
  [
    "phone",
    "전화번호",
    "tel",
    [],
    { placeholder: "010-1234-5678", pattern: "010-[0-9]{4}-[0-9]{4}" },
  ],
];
const signupFields = [
  ...adminFields,
  ["password", "비밀번호", "password", [], { minlength: 8 }],
  ["role", "역할", "select", choice(["OPERATION", "CS"])],
];
function renderAuth() {
  const s = signupMode;
  $("auth-title").textContent = s ? "관리자 가입 신청" : "관리자 로그인";
  $("auth-sub").textContent = s
    ? "가입 신청 후 관리자 승인을 기다려 주세요."
    : "관리자 계정으로 업무를 시작하세요.";
  $("auth-error").hidden = true;
  const form = makeForm(
    s ? signupFields : authSpecs,
    {},
    s ? "가입 신청" : "로그인",
    async (data) => {
      if (s) {
        await api("/admins/signup", "POST", data);
        signupMode = false;
        renderAuth();
        notify("가입 신청이 완료되었습니다. 승인 후 로그인하세요.");
      } else {
        const result = await api("/admins/login", "POST", data);
        if (!result || !result.id)
          throw new Error("관리자 로그인 응답을 확인하세요.");
        me = result;
        showApp();
      }
    },
  );
  $("auth-form").replaceWith(form);
  form.id = "auth-form";
  $("auth-switch").replaceChildren(
    document.createTextNode(
      s ? "이미 계정이 있나요? " : "관리자 계정이 없나요? ",
    ),
    el(
      "button",
      {
        class: "link",
        type: "button",
        onclick: () => {
          signupMode = !signupMode;
          renderAuth();
        },
      },
      s ? "로그인" : "가입 신청",
    ),
  );
}
function showApp() {
  $("auth").hidden = true;
  $("app").hidden = false;
  updateUser();
  navigate("admins");
}
function updateUser() {
  $("user-name").textContent = me?.name || "관리자";
  $("user-role").textContent = labels[me?.role] || me?.role || "관리자 계정";
  $("avatar").textContent = (me?.name || "A").slice(0, 1);
}
function navigate(key) {
  if (!me) return;
  current = key;
  epoch++;
  listSeq++;
  $("crumb").textContent = routes[key][1];
  $("nav").replaceChildren(
    ...Object.entries(routes).map(([k, [ic, name]]) =>
      el(
        "button",
        {
          type: "button",
          class: "nav-btn" + (k === key ? " active" : ""),
          onclick: () => navigate(k),
        },
        el("span", { class: "nav-icon" }, ic),
        name,
      ),
    ),
  );
  document.querySelector(".sidebar").classList.remove("open");
  if (key === "profile") profile();
  else list(key);
}
function pageHead(title, desc, action) {
  return el(
    "div",
    { class: "page-head" },
    el("div", {}, el("h1", {}, title), el("p", {}, desc)),
    action,
  );
}
function panel(...nodes) {
  return el("section", { class: "panel" }, ...nodes);
}
function fmt(k, v) {
  if (v === null || v === undefined || v === "") return "—";
  if (k === "price" || k === "totalPrice")
    return Number(v).toLocaleString("ko-KR") + "원";
  if (k === "rating") return Number(v).toLocaleString("ko-KR") + "점";
  if (k === "createdAt" || k === "approvedAt")
    return String(v).replace("T", " ").slice(0, 16);
  if (k === "stock" || k === "orderQuantity" || k === "totalOrders")
    return Number(v).toLocaleString("ko-KR");
  return labels[v] || String(v);
}
function cell(k, v) {
  if (["status", "orderStatus", "role", "adminRole"].includes(k) && v != null) {
    const color = ["ACTIVE", "ON_SALE", "DELIVERED"].includes(v)
      ? "green"
      : ["PREPARING", "PENDING", "SOLD_OUT"].includes(v)
        ? "amber"
        : ["CANCELLED", "SUSPENDED", "REJECTED", "DISCONTINUED"].includes(v)
          ? "red"
          : ["SHIPPING", "SUPER", "OPERATION", "CS"].includes(v)
            ? "blue"
            : "";
    return el("span", { class: "badge " + color }, fmt(k, v));
  }
  if (k === "orderNumber")
    return el("span", { class: "order-number", title: v || "" }, fmt(k, v));
  return document.createTextNode(fmt(k, v));
}
function table(key, rows, refresh) {
  const c = cfg[key];
  if (!rows.length)
    return el(
      "div",
      { class: "empty" },
      "조회된 데이터가 없습니다.",
      el("br"),
      c.create
        ? "검색 조건을 변경하거나 새 데이터를 등록하세요."
        : "검색 조건을 변경해 다시 조회하세요.",
    );
  const head = el(
    "tr",
    {},
    ...c.cols.map(([, t]) => el("th", {}, t)),
    el("th", {}, "관리"),
  );
  const body = rows.map((r) =>
    el(
      "tr",
      {},
      ...c.cols.map(([k]) =>
        el(
          "td",
          { class: ["id", "orderId"].includes(k) ? "id-cell" : "" },
          k === "content"
            ? el("span", { class: "review-preview" }, fmt(k, r[k]))
            : cell(k, r[k]),
        ),
      ),
      el(
        "td",
        {},
        button("상세 보기", () => openDetail(key, r[c.id], refresh), "small"),
      ),
    ),
  );
  return el(
    "div",
    { class: "table-wrap" },
    el("table", {}, el("thead", {}, head), el("tbody", {}, ...body)),
  );
}
function unwrap(key, d) {
  if (!d) throw new Error("서버가 목록 데이터를 반환하지 않았습니다.");
  const rows = cfg[key].list ? d[cfg[key].list] : d.content;
  if (!Array.isArray(rows))
    throw new Error("목록 응답 구조가 예상과 다릅니다.");
  return {
    rows,
    total: d.totalElements ?? d.page?.totalElements ?? rows.length,
    pages: d.totalPages ?? d.page?.totalPages ?? 1,
  };
}
function queryFor(key, f) {
  const q = { ...f };
  const exclusive = {
    products: ["name", "category", "status"],
    reviews: ["customerName", "productName", "rating"],
  }[key];
  if (exclusive) {
    for (const field of exclusive) if (q.mode !== field) delete q[field];
    delete q.mode;
  }
  return q;
}
function list(key) {
  const e = epoch,
    c = cfg[key];
  let f = {
    page: 1,
    size: 10,
    sortBy: c.sort[0][0],
    direction: key === "customers" ? "asc" : "desc",
    ...(key === "reviews"
      ? { mode: "customerName" }
      : {
          status: "",
          ...(key === "products" ? { mode: "name" } : { keyword: "" }),
        }),
    ...(key === "admins" ? { role: "" } : {}),
  };
  const body = el("div"),
    count = el("span", { class: "data-count" }, "불러오는 중"),
    filters = el("form", { class: "filters" });
  const searchName = key === "products" ? "name" : "keyword";
  const search = field([
    searchName,
    "검색어",
    "search",
    [],
    {
      required: false,
      placeholder:
        key === "orders"
          ? "주문번호 / 고객명"
          : key === "products"
            ? "상품명"
            : "이름 / 이메일",
    },
  ]);
  search.classList.add("search");
  const status = c.status
    ? field([
        "status",
        "상태",
        "select",
        [["", "전체"], ...choice(c.status)],
        {
          required: false,
        },
      ])
    : null;
  const sort = field(["sortBy", "정렬 기준", "select", c.sort], f.sortBy),
    direction = field(
      [
        "direction",
        "정렬 순서",
        "select",
        [
          ["desc", "내림차순"],
          ["asc", "오름차순"],
        ],
      ],
      f.direction,
    ),
    size = field(
      [
        "size",
        "페이지 크기",
        "select",
        [
          [1, "1개"],
          [5, "5개"],
          [10, "10개"],
          [20, "20개"],
          [50, "50개"],
        ],
      ],
      10,
    );
  size.classList.add("compact");
  const modes = {
    products: () => [
      ["name", "상품명", search],
      [
        "category",
        "카테고리",
        field([
          "category",
          "카테고리",
          "select",
          [["", "전체"], ...choice(categories)],
          { required: false },
        ]),
      ],
      ["status", "상태", status],
    ],
    reviews: () => [
      [
        "customerName",
        "고객명",
        field(["customerName", "고객명", "search", [], { required: false }]),
      ],
      [
        "productName",
        "상품명",
        field(["productName", "상품명", "search", [], { required: false }]),
      ],
      [
        "rating",
        "평점",
        field([
          "rating",
          "평점",
          "select",
          [
            ["", "전체"],
            ...[5, 4, 3, 2, 1].map((rating) => [rating, fmt("rating", rating)]),
          ],
          { required: false },
        ]),
      ],
    ],
  }[key]?.();
  const mode = modes
    ? field(
        [
          "mode",
          "검색 방식",
          "select",
          modes.map(([key, label]) => [key, label]),
        ],
        f.mode,
      )
    : null;
  const lookup = modes
    ? modes.map(([, , control]) => control)
    : [search, status];
  const role =
    key === "admins"
      ? field([
          "role",
          "역할",
          "select",
          [["", "전체"], ...choice(roles)],
          { required: false },
        ])
      : null;
  filters.append(
    ...[mode, ...lookup, role, sort, direction, size].filter(Boolean),
    el("button", { type: "submit", class: "btn primary" }, "조회"),
    button("초기화", () => list(key)),
  );
  if (mode) {
    const sync = () => {
      for (const [field, , control] of modes) {
        control.hidden = filters.elements.mode.value !== field;
      }
    };
    mode.querySelector("select").addEventListener("change", sync);
    sync();
  }
  filters.addEventListener("submit", (ev) => {
    ev.preventDefault();
    f = { ...Object.fromEntries(new FormData(filters)), page: 1 };
    load();
  });
  main.replaceChildren(
    pageHead(
      c.title,
      c.desc,
      c.create ? button("+ " + c.create, () => create(key), "primary") : null,
    ),
    panel(
      el("div", { class: "panel-title" }, el("h2", {}, "전체 목록"), count),
      filters,
      key === "products"
        ? el(
            "div",
            { class: "filter-note" },
            "현재 상품 API는 검색어·카테고리·상태 중 하나씩 조회합니다.",
          )
        : key === "reviews"
          ? el(
              "div",
              { class: "filter-note" },
              "고객명, 상품명, 평점 중 한 가지 조건으로 조회합니다.",
            )
          : null,
      body,
    ),
  );
  async function load() {
    const seq = ++listSeq;
    body.replaceChildren(
      el("div", { class: "loading" }, "서버에서 데이터를 불러오는 중…"),
    );
    try {
      const d = unwrap(
        key,
        await api("/" + key, "GET", undefined, queryFor(key, f)),
      );
      if (e !== epoch || seq !== listSeq) return;
      if (f.page > Math.max(1, d.pages)) {
        f.page = Math.max(1, d.pages);
        return load();
      }
      count.textContent = "전체 " + Number(d.total).toLocaleString() + "건";
      body.replaceChildren(
        table(key, d.rows, load),
        el(
          "div",
          { class: "pagination" },
          el("span", {}, `전체 ${d.total}건 · ${f.size}개씩`),
          el(
            "div",
            { class: "pager" },
            el(
              "button",
              {
                class: "btn small",
                disabled: f.page <= 1,
                onclick: () => {
                  f.page--;
                  load();
                },
              },
              "이전",
            ),
            `${f.page} / ${Math.max(1, d.pages)}`,
            el(
              "button",
              {
                class: "btn small",
                disabled: f.page >= d.pages,
                onclick: () => {
                  f.page++;
                  load();
                },
              },
              "다음",
            ),
          ),
        ),
      );
    } catch (err) {
      if (e !== epoch || seq !== listSeq) return;
      count.textContent = "조회 실패";
      body.replaceChildren(
        el("div", { class: "notice error" }, err.message),
        el("div", { class: "quick" }, button("다시 조회", load)),
      );
    }
  }
  load();
}
const customerFields = [
  ["customerName", "고객명"],
  ["email", "이메일", "email"],
  ["phoneNumber", "전화번호", "tel"],
];
const productFields = [
  ["name", "상품명"],
  ["category", "카테고리", "select", choice(categories)],
  ["price", "가격 (원)", "number", [], { min: 0, step: 1 }],
];
function modal(title, ...nodes) {
  $("dialog-title").textContent = title;
  $("dialog-body").replaceChildren(...nodes.filter((node) => node != null));
  if (!dialog.open) dialog.showModal();
}
function operationForm(
  title,
  specs,
  values,
  path,
  method = "POST",
  success = "저장되었습니다.",
) {
  modal(
    title,
    makeForm(specs, values, "저장", async (d) => {
      await api(path, method, d);
      dialog.close();
      notify(success);
      navigate(current);
    }),
  );
}
async function createReview() {
  const specs = [
    [
      "orderId",
      "주문 ID",
      "number",
      [],
      { min: 1, step: 1, list: "review-order-options" },
    ],
    ["rating", "평점", "number", [], { min: 1, max: 5, step: 1 }],
    ["content", "리뷰 내용", "textarea"],
  ];
  const form = makeForm(specs, {}, "리뷰 등록", async (data) => {
    if (!data.content) throw new Error("리뷰 내용을 입력하세요.");
    await api("/reviews", "PUT", data);
    dialog.close();
    notify("리뷰가 등록되었습니다.");
    navigate("reviews");
  });
  const guide = "주문 관리에서 주문 ID를 확인하거나 입력란에 직접 입력하세요.";
  const preview = el("p", { class: "notice" }, guide);
  modal("리뷰 등록", preview, form);
  let orders;
  try {
    const page = await api("/orders", "GET", undefined, { page: 1, size: 50 });
    orders = unwrap("orders", page).rows;
  } catch {
    return;
  }
  if (!dialog.open || !$("dialog-body").contains(form) || !orders.length)
    return;
  const orderInput = form.elements.orderId;
  form.append(
    el(
      "datalist",
      { id: "review-order-options" },
      ...orders.map((order) =>
        el(
          "option",
          { value: order.orderId },
          order.customerName + " · " + order.productName,
        ),
      ),
    ),
  );
  const updatePreview = () => {
    const selected = orders.find(
      (order) => String(order.orderId) === orderInput.value,
    );
    preview.textContent = selected
      ? selected.customerName +
        " · " +
        selected.productName +
        " · " +
        selected.orderNumber
      : guide;
  };
  orderInput.addEventListener("input", updatePreview);
  updatePreview();
}
async function create(key) {
  if (key === "reviews") return createReview();
  if (key === "admins")
    return operationForm(
      "관리자 가입 신청",
      signupFields,
      {},
      "/admins/signup",
      "POST",
      "가입 신청이 등록되었습니다.",
    );
  if (key === "customers")
    return operationForm("고객 등록", customerFields, {}, "/customers");
  if (key === "products")
    return operationForm(
      "상품 등록",
      [
        ...productFields,
        ["stock", "초기 재고", "number", [], { min: 0, step: 1 }],
        ["status", "상품 상태", "select", choice(productStatuses)],
      ],
      {},
      "/products",
    );
  const specs = [
    [
      "customerId",
      "고객 ID",
      "number",
      [],
      { min: 1, step: 1, list: "customer-options" },
    ],
    [
      "productId",
      "상품 ID",
      "number",
      [],
      { min: 1, step: 1, list: "product-options" },
    ],
    ["orderQuantity", "주문 수량", "number", [], { min: 1, step: 1 }],
  ];
  const form = makeForm(specs, { orderQuantity: 1 }, "주문 생성", async (d) => {
    const result = await api("/orders", "POST", d);
    dialog.close();
    notify("주문 생성 완료 · ID " + (result?.orderId ?? "—"));
    navigate("orders");
  });
  const preview = el(
    "div",
    { class: "notice" },
    "고객·상품 ID는 목록에서 확인하거나 입력란에 직접 입력하세요.",
  );
  modal("CS 주문 생성", preview, form);
  const loads = await Promise.allSettled([
    api("/customers", "GET", undefined, { page: 1, size: 50 }),
    api("/products", "GET", undefined, { page: 1, size: 50 }),
  ]);
  if (!dialog.open || !$("dialog-body").contains(form)) return;
  for (let i = 0; i < 2; i++) {
    if (loads[i].status !== "fulfilled") continue;
    const k = i ? "products" : "customers";
    let rows;
    try {
      rows = unwrap(k, loads[i].value).rows;
    } catch {
      continue;
    }
    const dl = el(
      "datalist",
      { id: i ? "product-options" : "customer-options" },
      ...rows.map((r) =>
        el(
          "option",
          { value: r.id },
          i
            ? `${r.name} · ${fmt("price", r.price)} · 재고 ${r.stock}`
            : r.customerName,
        ),
      ),
    );
    form.append(dl);
    if (i) {
      const update = () => {
        const p = rows.find(
          (x) => String(x.id) === form.elements.productId.value,
        );
        const qty = Number(form.elements.orderQuantity.value);
        preview.textContent = p
          ? `${p.name} · 현재 재고 ${p.stock}개 · 예상 금액 ${fmt("price", p.price * qty)} (최종 검증은 서버에서 처리)`
          : "상품 ID를 입력하세요. 첫 50개 상품을 자동 완성으로 제공합니다.";
      };
      form.elements.productId.addEventListener("input", update);
      form.elements.orderQuantity.addEventListener("input", update);
    }
  }
}
const detailFields = {
  admins: [...cfg.admins.cols, ["approvedAt", "승인일"]],
  customers: cfg.customers.cols.filter(([k]) => k !== "id"),
  products: [...cfg.products.cols, ["adminEmail", "관리자 이메일"]],
  reviews: [
    ["customerName", "고객명"],
    ["email", "고객 이메일"],
    ["productName", "상품명"],
    ["rating", "평점"],
    ["createdAt", "등록일"],
    ["content", "리뷰 내용"],
  ],
  orders: [
    ...cfg.orders.cols,
    ["customerEmail", "고객 이메일"],
    ["adminEmail", "관리자 이메일"],
    ["adminRole", "관리자 역할"],
  ],
};
async function openDetail(key, id, refresh) {
  const token = epoch,
    request = ++detailSeq;
  modal(
    cfg[key].title + " · 상세",
    el("div", { class: "loading" }, "불러오는 중…"),
  );
  try {
    const d = await api("/" + key + "/" + id);
    if (!dialog.open || token !== epoch || request !== detailSeq) return;
    if (!d) throw new Error("상세 응답이 비어 있습니다.");
    const path = "/" + key + "/" + id;
    const actions = el("div", { class: "dialog-actions" });
    const action = (
      title,
      specs,
      values,
      suffix = "",
      msg = "변경되었습니다.",
    ) =>
      button(title, () =>
        operationForm(title, specs, values, path + suffix, "PUT", msg),
      );
    const destructive = (title, suffix = "", method = "DELETE", body) =>
      button(
        title,
        () => confirmAction(title, path + suffix, method, body),
        "danger",
      );
    if (key === "admins") {
      actions.append(
        action("정보 수정", adminFields, d),
        action(
          "역할 변경",
          [["role", "관리자 역할", "select", choice(roles)]],
          d,
          "/role",
        ),
        action(
          "상태 변경",
          [["status", "관리자 상태", "select", choice(adminStatuses)]],
          d,
          "/status",
        ),
      );
      if (d.status === "PENDING") {
        actions.append(
          button(
            "가입 승인",
            () =>
              confirmAction("가입 승인", path + "/approve", "PUT", undefined),
            "primary",
          ),
          action(
            "가입 거절",
            [["rejectReason", "거절 사유", "textarea"]],
            {},
            "/reject",
          ),
        );
      }
      actions.append(destructive("관리자 삭제"));
    } else if (key === "customers") {
      actions.append(
        action("정보 수정", customerFields, d),
        action(
          "상태 변경",
          [["status", "고객 상태", "select", choice(customerStatuses)]],
          d,
          "/status",
        ),
        destructive("고객 삭제"),
      );
    } else if (key === "products") {
      actions.append(
        action("상품 수정", productFields, d),
        action(
          "재고 변경",
          [["stock", "변경 후 재고", "number", [], { min: 0, step: 1 }]],
          d,
          "/stock",
        ),
        action(
          "판매 상태 변경",
          [["status", "상품 상태", "select", choice(productStatuses)]],
          d,
          "/status",
        ),
        destructive("상품 삭제", "", "DELETE", {}),
      );
    } else if (key === "reviews") {
      actions.append(
        button(
          "리뷰 삭제",
          () => confirmAction("리뷰 삭제", path, "DELETE", undefined, refresh),
          "danger",
        ),
      );
    } else {
      const next = { PREPARING: "SHIPPING", SHIPPING: "DELIVERED" }[
        d.orderStatus
      ];
      if (next)
        actions.append(
          button(
            labels[next] + (next === "SHIPPING" ? "으로 변경" : "로 변경"),
            () =>
              confirmAction(
                labels[next] + (next === "SHIPPING" ? "으로 변경" : "로 변경"),
                path + "/status",
                "PUT",
                { status: next },
              ),
            "primary",
          ),
        );
      if (d.orderStatus === "PREPARING")
        actions.append(
          button(
            "주문 취소",
            () =>
              operationForm(
                "주문 취소",
                [["cancelReason", "취소 사유", "textarea"]],
                {},
                path + "/cancel",
                "PUT",
                "주문이 취소되었습니다. 상품 목록에서 재고를 확인하세요.",
              ),
            "danger",
          ),
        );
      if (!actions.children.length)
        actions.append(
          el(
            "span",
            { class: "hint" },
            "현재 상태에서는 추가 상태 변경 또는 취소가 불가능합니다.",
          ),
        );
    }
    modal(
      cfg[key].title + " · #" + id,
      el(
        "dl",
        { class: "details" },
        ...detailFields[key].map(([k, t]) =>
          el(
            "div",
            k === "content" ? { class: "review-detail-content" } : {},
            el("dt", {}, t),
            el("dd", {}, cell(k, d[k])),
          ),
        ),
      ),
      key === "customers"
        ? el(
            "p",
            { class: "hint" },
            "총 주문 수는 취소 건을 제외하며, 총 구매 금액은 취소 건을 포함한 서버 집계입니다.",
          )
        : null,
      actions,
    );
  } catch (e) {
    if (dialog.open && token === epoch && request === detailSeq)
      modal("조회 실패", el("div", { class: "notice error" }, e.message));
  }
}
function confirmAction(
  title,
  path,
  method,
  body,
  refresh = () => navigate(current),
) {
  const err = el("div", { class: "inline-error", hidden: true });
  const submit = button(
    "확인",
    async () => {
      submit.disabled = true;
      err.hidden = true;
      try {
        await api(path, method, body);
        dialog.close();
        notify(title + " 완료");
        refresh();
      } catch (e) {
        err.textContent = e.message;
        err.hidden = false;
      } finally {
        submit.disabled = false;
      }
    },
    "primary",
  );
  modal(
    title,
    el(
      "p",
      { class: "notice" },
      title + "을(를) 진행하시겠습니까? 서버의 검증 결과에 따라 처리됩니다.",
    ),
    err,
    el(
      "div",
      { class: "dialog-actions" },
      button("돌아가기", () => dialog.close()),
      submit,
    ),
  );
}

async function profile() {
  const e = epoch;
  main.replaceChildren(
    pageHead("내 프로필", "관리자 개인정보와 비밀번호를 변경할 수 있습니다."),
    el("div", { class: "loading" }, "불러오는 중…"),
  );
  try {
    const d = await api("/admins/me");
    if (e !== epoch) return;
    const pfields = [
      ["name", "이름"],
      ["email", "이메일", "email"],
      [
        "phoneNumber",
        "전화번호",
        "tel",
        [],
        { pattern: "010-[0-9]{4}-[0-9]{4}" },
      ],
    ];
    const pform = makeForm(pfields, d, "정보 저장", async (v) => {
      const r = await api("/admins/me", "PUT", v);
      me.name = r?.name ?? v.name;
      me.email = r?.email ?? v.email;
      updateUser();
      notify("프로필을 저장했습니다.");
    });
    const pass = makeForm(
      [
        ["currentPassword", "현재 비밀번호", "password"],
        ["newPassword", "새 비밀번호", "password", [], { minlength: 8 }],
      ],
      {},
      "비밀번호 변경",
      async (v) => {
        await api("/admins/me/password", "PUT", v);
        pass.reset();
        notify("비밀번호가 변경되었습니다.");
      },
    );
    main.replaceChildren(
      pageHead("내 프로필", "관리자 개인정보와 비밀번호를 변경할 수 있습니다."),
      el(
        "div",
        { class: "profile-grid" },
        panel(el("h2", {}, "기본 정보"), pform),
        panel(el("h2", {}, "비밀번호 변경"), pass),
      ),
    );
  } catch (err) {
    if (e === epoch)
      main.replaceChildren(
        pageHead("내 프로필", "관리자 개인정보"),
        el("div", { class: "notice error" }, err.message),
      );
  }
}
$("close-dialog").addEventListener("click", () => dialog.close());
$("logout").addEventListener("click", async () => {
  try {
    await api("/admins/logout", "POST");
    showAuth();
    notify("로그아웃되었습니다.");
  } catch (err) {
    notify(err.message, true);
  }
});
$("menu-toggle").addEventListener("click", () =>
  document.querySelector(".sidebar").classList.toggle("open"),
);
renderAuth();
async function restoreSession() {
  try {
    const profile = await api("/admins/me");
    if (!me && profile?.name) {
      me = profile;
      showApp();
    }
  } catch (error) {
    if (error.status !== 401) notify(error.message, true);
  }
}
restoreSession();
