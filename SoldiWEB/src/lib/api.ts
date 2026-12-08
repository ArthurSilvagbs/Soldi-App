async function getData() {
    const url = "http://localhost:8080";
    try {
        const response = await fetch(url);
        if (!response.ok) {
            throw new Error(`Response status: ${response.status}`);
        }

        const result = await response.json();
        console.log(result);
    } catch (error) {
        if (error instanceof Error) {
            console.error(error.message);
        }
    }
}

export async function login(email: string, senha: string) {

    const response = await fetch("http://localhost:8080/auth/login", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({ email, senha })
    });

    if (!response.ok) {
        throw new Error("Email ou senha inválidos");
    }

    const data = await response.json();

    return data.token;
}

export async function register(nome: string, email: string, senha: string) {
    const response = await fetch("http://localhost:8080/auth/register", {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({ nome, email, senha })
    });

    if (!response.ok) {
        throw new Error("Falha ao criar conta");
    }

    return await response.json();
}
