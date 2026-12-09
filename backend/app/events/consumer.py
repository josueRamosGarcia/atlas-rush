"""Hilo en segundo plano que consume la cola atlas.events."""

import json
import logging
import threading

import pika
from pymongo.database import Database

from app.core.config import get_settings
from app.events.publisher import QUEUE, connection_params
from app.events.service import EventService

logger = logging.getLogger(__name__)

RETRY_SECONDS = 5


class EventConsumer:
    def __init__(self, db: Database):
        self.service = EventService(db)
        self._stop = threading.Event()
        self._thread = threading.Thread(target=self._run, name="event-consumer", daemon=True)

    def start(self) -> None:
        self._thread.start()

    def stop(self) -> None:
        self._stop.set()

    def _on_message(self, channel, method, properties, body) -> None:
        try:
            self.service.handle(json.loads(body))
        except Exception:
            logger.exception("Evento inválido o con error; se descarta para no ciclar")
        channel.basic_ack(delivery_tag=method.delivery_tag)  # ack manual, después de procesar

    def _run(self) -> None:
        while not self._stop.is_set():
            try:
                connection = pika.BlockingConnection(connection_params(get_settings().cloudamqp_url))
                channel = connection.channel()
                channel.queue_declare(queue=QUEUE, durable=True)
                channel.basic_qos(prefetch_count=1)
                channel.basic_consume(queue=QUEUE, on_message_callback=self._on_message)
                logger.info("Consumidor conectado a la cola %s", QUEUE)
                while not self._stop.is_set():
                    connection.process_data_events(time_limit=1)
                connection.close()
            except Exception as exc:
                logger.error("Consumidor desconectado (%s); reintento en %ss", type(exc).__name__, RETRY_SECONDS)
                self._stop.wait(RETRY_SECONDS)
