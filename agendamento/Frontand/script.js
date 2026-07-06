const API_URL = "http://localhost:8093/api/agendamentos";

// 1. Função para carregar e listar os agendamentos na tela
// 1. Atualizado: Lista os agendamentos inserindo um botão "Deletar" ao lado de cada um
async function listarAgendamentos(listaParaExibir) {
    try {
        // Se não passarmos uma lista filtrada por parâmetro, ele busca todas do banco
        let agendamentos = listaParaExibir;
        if (!agendamentos) {
            const response = await fetch(API_URL);
            agendamentos = await response.json();
        }
        
        const lista = document.getElementById("listaAgendamentos");
        lista.innerHTML = ""; 

        agendamentos.forEach(item => {
            const li = document.createElement("li");
            li.style.display = "flex";
            li.style.justifyContent = "space-between";
            li.style.alignItems = "center";
            
            // Texto do agendamento
            const texto = document.createTextNode(`${item.nomeAluno} - ${item.sala.nome} dia ${item.data} às ${item.horario}`);
            li.appendChild(texto);

            // Botão de deletar integrado
            const botaoDeletar = document.createElement("button");
            botaoDeletar.textContent =   "  Deletar";
            botaoDeletar.style.width = "auto";
            botaoDeletar.style.marginTop = "0";
            botaoDeletar.style.backgroundColor = "#dc3545";
            botaoDeletar.style.padding = "5px 10px";
            botaoDeletar.style.fontSize = "12px";
            
            // Quando clicar no botão, chama a rota DELETE do Java passando o ID do agendamento
            botaoDeletar.onclick = () => deletarAgendamento(item.id);
            
            li.appendChild(botaoDeletar);
            lista.appendChild(li);
        });
    } catch (error) {
        console.error("Erro ao buscar agendamentos:", error);
    }
}

// 2. NOVA FUNÇÃO: Dispara o DELETE para o Java
async function deletarAgendamento(id) {
    if (confirm("Tem certeza que deseja cancelar esta reserva?")) {
        try {
            const response = await fetch(`${API_URL}/${id}`, {
                method: "DELETE"
            });

            if (response.ok) {
                alert("Reserva cancelada com sucesso!");
                listarAgendamentos(); // Recarrega a lista atualizada
            } else {
                alert("Erro ao deletar do servidor.");
            }
        } catch (error) {
            alert("Erro de conexão.");
        }
    }
}

// 3. NOVA FUNÇÃO: Dispara a busca por nome toda vez que o usuário digita algo
async function pesquisarAgendamentos() {
    const nome = document.getElementById("campoPesquisa").value;
    
    // Se o campo estiver vazio, traz todo mundo de volta
    if (nome.trim() === "") {
        listarAgendamentos();
        return;
    }

    try {
        const response = await fetch(`${API_URL}/pesquisa?nome=${nome}`);
        const agendamentosFiltrados = await response.json();
        listarAgendamentos(agendamentosFiltrados); // Passa a lista filtrada para desenhar na tela
    } catch (error) {
        console.error("Erro na pesquisa:", error);
    }
}

// 2. Evento para capturar o envio do formulário e enviar para o Java (POST)
document.getElementById("formAgendamento").addEventListener("submit", async (e) => {
    e.preventDefault(); // Impede a página de recarregar

    // Captura os valores digitados na tela
    const nomeAluno = document.getElementById("nomeAluno").value;
    const salaId = document.getElementById("salaId").value;
    const data = document.getElementById("data").value;
    const horario = document.getElementById("horario").value + ":00"; // Formata para HH:MM:SS exigido pelo Java

    // Monta o objeto exatamente no formato JSON que o Java espera receber
    // Monta o objeto exatamente no formato que o Spring Boot precisa para mapear
    const dadosAgendamento = {
        nomeAluno: nomeAluno,
        data: data,
        horario: horario, // Já está com o ":00" concatenado acima
        sala: {
            id: Number(salaId), // Garante que vai como número puro
            nome: "",           // Evita que o Hibernate reclame de campos nulos
            capacidade: 0
        }
    };

try {
        const response = await fetch(API_URL, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(dadosAgendamento)
        });

        // Se o status for 200 até 299
        if (response.ok) {
            alert("Reserva realizada com sucesso!");
            document.getElementById("formAgendamento").reset();
            listarAgendamentos();
        } else {
            // Se der erro 400 (Bad Request), o Java manda o texto do erro aqui!
            const textoErro = await response.text();
            alert("O Servidor Java Recusou: " + textoErro);
        }
    } catch (error) {
        alert("Erro crítico na requisição: " + error.message);
    }
});

// Executa a listagem assim que a página abrir
listarAgendamentos();