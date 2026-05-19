// ============================================================
// EXEMPLO DE INTEGRACAO COM A API
// ============================================================
// Cole estas funcoes em qualquer projeto JS (Vanilla, React,
// Vue, etc) e ajuste a API_URL conforme o ambiente.
// ============================================================

const API_URL = "http://localhost:8080/api";

// ============================================================
// Helpers
// ============================================================

// Token guardado no localStorage. Em apps com mais seguranca,
// considere usar cookie httpOnly emitido pelo backend.
function getToken() {
    return localStorage.getItem("token");
}

function setToken(token) {
    localStorage.setItem("token", token);
}

function clearToken() {
    localStorage.removeItem("token");
    localStorage.removeItem("usuario");
}

function setUsuario(u) {
    localStorage.setItem("usuario", JSON.stringify(u));
}

function getUsuario() {
    const u = localStorage.getItem("usuario");
    return u ? JSON.parse(u) : null;
}

// Wrapper de fetch que injeta o token e trata erros padronizados.
async function apiFetch(path, options = {}) {
    const headers = {
        "Content-Type": "application/json",
        ...(options.headers || {}),
    };

    const token = getToken();
    if (token) {
        headers["Authorization"] = `Bearer ${token}`;
    }

    const response = await fetch(`${API_URL}${path}`, { ...options, headers });

    // 401 -> token invalido ou expirado: limpa e redireciona
    if (response.status === 401) {
        clearToken();
        // window.location.href = "/login.html";
        throw new Error("Sessao expirada. Faca login novamente.");
    }

    if (!response.ok) {
        const error = await response.json().catch(() => ({ message: "Erro desconhecido" }));
        throw new Error(error.message || `Erro ${response.status}`);
    }

    // 204 No Content
    if (response.status === 204) return null;

    return response.json();
}

// ============================================================
// AUTENTICACAO
// ============================================================

// Cadastra um novo usuario.
// dados = { username, nome, email, password, telefone? }
async function cadastrar(dados) {
    const response = await apiFetch("/auth/register", {
        method: "POST",
        body: JSON.stringify(dados),
    });
    setToken(response.token);
    setUsuario(response.usuario);
    return response;
}

// Login com username (ou email) + password.
async function login(username, password) {
    const response = await apiFetch("/auth/login", {
        method: "POST",
        body: JSON.stringify({ username, password }),
    });
    setToken(response.token);
    setUsuario(response.usuario);
    return response;
}

function logout() {
    clearToken();
    // window.location.href = "/login.html";
}

function estaAutenticado() {
    return !!getToken();
}

// ============================================================
// CRUD DE USUARIO
// ============================================================

// Pega os dados do usuario logado (do token).
async function meuPerfil() {
    return apiFetch("/usuarios/me");
}

async function listarUsuarios() {
    return apiFetch("/usuarios");
}

async function buscarUsuario(id) {
    return apiFetch(`/usuarios/${id}`);
}

// Atualiza nome, email e telefone.
async function atualizarUsuario(id, dados) {
    return apiFetch(`/usuarios/${id}`, {
        method: "PUT",
        body: JSON.stringify(dados),
    });
}

// Troca senha.
async function alterarSenha(id, senhaAtual, novaSenha) {
    return apiFetch(`/usuarios/${id}/senha`, {
        method: "PATCH",
        body: JSON.stringify({ senhaAtual, novaSenha }),
    });
}

async function deletarUsuario(id) {
    return apiFetch(`/usuarios/${id}`, { method: "DELETE" });
}

// ============================================================
// EXEMPLOS DE USO (em formularios)
// ============================================================

/*
// --- Tela de cadastro ---
document.getElementById("form-cadastro").addEventListener("submit", async (e) => {
    e.preventDefault();
    const form = new FormData(e.target);
    try {
        await cadastrar({
            username: form.get("username"),
            nome: form.get("nome"),
            email: form.get("email"),
            password: form.get("password"),
            telefone: form.get("telefone"),
        });
        alert("Cadastro feito!");
        window.location.href = "/dashboard.html";
    } catch (err) {
        alert("Erro: " + err.message);
    }
});

// --- Tela de login ---
document.getElementById("form-login").addEventListener("submit", async (e) => {
    e.preventDefault();
    const form = new FormData(e.target);
    try {
        await login(form.get("username"), form.get("password"));
        window.location.href = "/dashboard.html";
    } catch (err) {
        alert("Erro: " + err.message);
    }
});

// --- Verificar se esta logado no carregamento da pagina ---
if (!estaAutenticado()) {
    window.location.href = "/login.html";
} else {
    const perfil = await meuPerfil();
    document.getElementById("nome-usuario").textContent = perfil.nome;
}
*/

// Exporta como modulo se estiver usando bundler
// export { cadastrar, login, logout, estaAutenticado, meuPerfil,
//          listarUsuarios, buscarUsuario, atualizarUsuario,
//          alterarSenha, deletarUsuario };
