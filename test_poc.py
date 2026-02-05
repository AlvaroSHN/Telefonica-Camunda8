import requests
import time
import json

BASE_URL = "http://localhost:8080/api/simulate"

def test_happy_path():
    print("\n--- TESTE 1: CAMINHO FELIZ (Sucesso via Kafka/Simulação) ---")
    response = requests.get(f"{BASE_URL}/status-change?caseId=CASE-SUCCESS-01&newStatus=IN_PROGRESS&tier=GOLD")
    print(f"Status: {response.status_code}")
    print(f"Response: {json.dumps(response.json(), indent=2)}")

def test_resilience():
    print("\n--- TESTE 2: RESILIÊNCIA (Falha simulada, Retry e Incidente) ---")
    response = requests.get(f"{BASE_URL}/status-change?caseId=CASE-FAIL-02&newStatus=IN_PROGRESS&tier=SILVER")
    print(f"Status: {response.status_code}")
    print(f"Response: {json.dumps(response.json(), indent=2)}")

def test_idempotency():
    print("\n--- TESTE 3: IDEMPOTÊNCIA (Evitar duplicidade) ---")
    case_id = "CASE-IDEMPOTENT-03"
    print(f"Enviando primeiro evento para {case_id}...")
    requests.get(f"{BASE_URL}/status-change?caseId={case_id}&newStatus=IN_PROGRESS")
    print(f"Enviando segundo evento (duplicado) para {case_id}...")
    r2 = requests.get(f"{BASE_URL}/status-change?caseId={case_id}&newStatus=IN_PROGRESS")
    print(f"Response: {json.dumps(r2.json(), indent=2)}")

if __name__ == "__main__":
    print("Iniciando testes da PoC Thunderstruck...")
    try:
        test_happy_path()
        time.sleep(2)
        test_resilience()
        time.sleep(2)
        test_idempotency()
    except Exception as e:
        print(f"Erro ao conectar com a aplicação: {e}")
