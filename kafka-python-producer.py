import json
from kafka import KafkaProducer

producer = KafkaProducer(
    bootstrap_servers=['localhost:9092'],
    value_serializer=lambda x: json.dumps(x).encode('utf-8')
)

# JSON CORRIGIDO (Campos CamelCase igual ao Java)
dados_do_caso = {
    "caseId": "BR-9988",
    "timestamp": "2023-10-27T10:00:00Z", 
    "currentStatus": "EM_ANALISE",
    "eventType": "CASE_CREATED", 
    "channel": "App", 
    "description": "Cliente solicitou revisão"
}

print(f"Enviando: {dados_do_caso}")

producer.send(
    topic='case-updates', 
    value=dados_do_caso
)

producer.flush()
producer.close()
print("Mensagem enviada!")