#!/usr/bin/env bash
# Sobe o banco, o back-end e o front. Fechar a janela encerra o back-end.

RAIZ="$(cd "$(dirname "$0")" && pwd)"
cd "$RAIZ" || exit 1

# Lê somente as variáveis Pix previstas; o arquivo .env é opcional.
if [ -f "$RAIZ/.env" ]; then
    while IFS='=' read -r nome valor || [ -n "$nome" ]; do
        nome="${nome%%[[:space:]]*}"
        case "$nome" in
            PIX_CHAVE|PIX_NOME|PIX_CIDADE)
                valor="${valor%$'\r'}"
                valor="${valor#\"}"; valor="${valor%\"}"
                valor="${valor#\'}"; valor="${valor%\'}"
                export "$nome=$valor"
                ;;
        esac
    done < "$RAIZ/.env"
fi

BACK_PID=""

parar() {
    if [ -n "$BACK_PID" ]; then
        echo "Encerrando o back-end..."
        kill -TERM -- "-$BACK_PID" 2>/dev/null
    fi
}
trap parar EXIT

echo "Subindo o banco de dados..."
docker compose up -d || { echo "Não consegui subir o banco."; exit 1; }

if curl -sf http://localhost:8081/tamanhos > /dev/null; then
    echo "O back-end já está rodando, vou reaproveitar."
else
    echo "Subindo o back-end (log em backend.log)..."
    setsid ./mvnw -q spring-boot:run > "$RAIZ/backend.log" 2>&1 &
    BACK_PID=$!

    echo "Esperando o back-end ficar pronto..."
    PRONTO=0
    for i in $(seq 1 120); do
        if curl -sf http://localhost:8081/tamanhos > /dev/null; then
            PRONTO=1
            break
        fi
        if ! kill -0 "$BACK_PID" 2>/dev/null; then
            break
        fi
        sleep 1
    done

    if [ "$PRONTO" -ne 1 ]; then
        echo "O back-end não subiu. Veja o arquivo backend.log."
        exit 1
    fi
fi

echo "Abrindo o front..."
cd "$RAIZ/front" && ./mvnw -q compile javafx:run
