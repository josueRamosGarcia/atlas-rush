"""Publica eventos en RabbitMQ (CloudAMQP). Sin CLOUDAMQP_URL, se procesan en línea."""

import json
import logging

import pika
from pymongo.database import Database

from app.core.config import get_settings
from app.events.service import EventService

logger = logging.getLogger(__name__)

QUEUE = "atlas.events"


def connection_params(url: str) -> pika.URLParameters:
    params = pika.URLParameters(url)
    params.socket_timeout = 5
    params.blocked_connection_timeout = 5
    params.heartbeat = 30
    return params


def broker_enabled() -> bool:
    return bool(get_settings().cloudamqp_url)


def publish(db: Database, event: dict) -> None:
    """Manda el evento a la cola; si no hay cola o falla, lo procesa en línea para no perderlo."""
    url = get_settings().cloudamqp_url
    if url:
        try:
            connection = pika.BlockingConnection(connection_params(url))
            try:
                channel = connection.channel()
                channel.queue_declare(queue=QUEUE, durable=True)
                channel.basic_publish(
                    exchange="",
                    routing_key=QUEUE,
                    body=json.dumps(event).encode(),
                    properties=pika.BasicProperties(delivery_mode=2, content_type="application/json"),
                )
            finally:
                connection.close()
            logger.info("Evento %s publicado en la cola %s", event.get("type"), QUEUE)
            return
        except Exception as exc:  # la partida ya se guardó: nunca romper la respuesta por la cola
            logger.error("No se pudo publicar en RabbitMQ (%s); se procesa en línea", type(exc).__name__)
    try:
        EventService(db).handle(event)
    except Exception:
        logger.exception("Falló el procesamiento en línea del evento")
