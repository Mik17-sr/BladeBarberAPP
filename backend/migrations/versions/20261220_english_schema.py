"""Rename the database schema and stored enum values to English."""

from typing import Sequence, Union

import sqlalchemy as sa
from alembic import op


revision: str = "20261220_english_schema"
down_revision: Union[str, Sequence[str], None] = "7d4fde5a60e5"
branch_labels: Union[str, Sequence[str], None] = None
depends_on: Union[str, Sequence[str], None] = None


TABLE_RENAMES = (
    ("configuracion", "barbershop_settings"),
    ("configuracion_fidelidad", "loyalty_configurations"),
    ("configuracion_fila", "queue_configurations"),
    ("inventario", "inventory_items"),
    ("servicios", "services"),
    ("usuarios", "users"),
    ("administradores", "administrators"),
    ("api_tokens", "api_tokens"),
    ("barberos", "barbers"),
    ("clientes", "clients"),
    ("configuracion_comisiones", "commission_configurations"),
    ("egresos", "expenses"),
    ("muros", "walls"),
    ("notificaciones", "notifications"),
    ("promociones", "promotions"),
    ("citas", "appointments"),
    ("horarios", "schedules"),
    ("novedades_disponibilidad", "availability_notices"),
    ("publicaciones", "posts"),
    ("tarjetas_fidelidad", "loyalty_cards"),
    ("bloques_almuerzo", "lunch_breaks"),
    ("cita_servicio", "appointment_services"),
    ("comisiones", "commissions"),
    ("fila_espera", "waitlist_entries"),
    ("historial_beneficios", "benefit_history"),
    ("imagenes", "images"),
    ("inventario_movimientos", "inventory_movements"),
    ("pagos", "payments"),
    ("reprogramaciones", "appointment_reschedules"),
    ("resenas", "reviews"),
    ("fila_espera_servicios", "waitlist_entry_services"),
    ("perfiles", "profiles"),
    ("agendas", "schedule_entries"),
    ("barbero_servicio", "barber_services"),
    ("agenda_servicio", "schedule_entry_services"),
)


COLUMN_RENAMES = {
    "barbershop_settings": {
        "id_config": "configuration_id",
        "nombre_negocio": "business_name",
        "hora_apertura": "opening_time",
        "hora_cierre": "closing_time",
        "estado": "is_open",
    },
    "loyalty_configurations": {"clave": "key", "valor": "value"},
    "queue_configurations": {
        "id_config": "configuration_id",
        "fecha_inicio": "start_date",
        "fecha_fin": "end_date",
        "activa": "active",
        "intervalo_atencion": "service_interval_minutes",
    },
    "inventory_items": {
        "nombre": "name",
        "unidad_medida": "unit",
        "cantidad_actual": "current_quantity",
        "cantidad_minima": "minimum_quantity",
        "descripcion": "description",
        "alerta_activa": "low_stock_alert",
    },
    "services": {
        "id_servicio": "service_id",
        "nombre": "name",
        "descripcion": "description",
        "precio": "price",
        "duracion": "duration_minutes",
    },
    "users": {
        "id_usuario": "user_id",
        "nombre": "name",
        "usuario": "username",
        "telefono": "phone",
        "contrasena": "password_hash",
        "rol": "role",
        "estado": "is_active",
        "foto": "photo",
        "especialidad": "specialty",
    },
    "administrators": {"id_administrador": "administrator_id"},
    "api_tokens": {"id_usuario": "user_id"},
    "barbers": {"id_barbero": "barber_id"},
    "clients": {"id_cliente": "client_id"},
    "commission_configurations": {
        "id_servicio": "service_id",
        "porcentaje": "percentage",
        "vigente_desde": "effective_from",
        "vigente_hasta": "effective_until",
    },
    "expenses": {
        "categoria": "category",
        "descripcion": "description",
        "valor": "amount",
        "fecha": "date",
        "proveedor_responsable": "supplier",
        "registrado_por": "recorded_by",
    },
    "walls": {"id_muro": "wall_id", "id_usuario": "user_id"},
    "notifications": {
        "id_usuario": "user_id",
        "tipo": "type",
        "mensaje": "message",
        "leida": "read",
    },
    "promotions": {
        "id_promocion": "promotion_id",
        "nombre": "name",
        "descripcion": "description",
        "condiciones": "terms",
        "fecha_inicio": "start_date",
        "fecha_expiracion": "expiration_date",
        "activa": "active",
        "creado_por": "created_by",
    },
    "appointments": {
        "id_cita": "appointment_id",
        "fecha_cita": "appointment_date",
        "hora_cita": "appointment_time",
        "estado": "status",
        "id_cliente": "client_id",
        "id_barbero": "barber_id",
    },
    "schedules": {
        "id_horario": "schedule_id",
        "id_barbero": "barber_id",
        "dia": "weekday",
        "hora_inicio": "start_time",
        "hora_fin": "end_time",
    },
    "availability_notices": {
        "id_barbero": "barber_id",
        "fecha": "date",
        "tipo": "type",
        "motivo": "reason",
        "hora_afectada": "affected_time",
        "estado": "status",
        "aprobado_por": "approved_by",
    },
    "posts": {
        "id_publicacion": "post_id",
        "id_muro": "wall_id",
        "contenido": "content",
        "fecha": "date",
    },
    "loyalty_cards": {
        "id_cliente": "client_id",
        "visitas_acumuladas": "accumulated_visits",
        "beneficio_activo": "benefit_active",
        "fecha_beneficio": "benefit_date",
    },
    "lunch_breaks": {
        "id_barbero": "barber_id",
        "fecha": "date",
        "hora_inicio": "start_time",
        "hora_fin": "end_time",
        "automatico": "automatic",
        "id_cita_origen": "source_appointment_id",
    },
    "appointment_services": {"id_cita": "appointment_id", "id_servicio": "service_id"},
    "commissions": {
        "id_barbero": "barber_id",
        "id_cita": "appointment_id",
        "id_configuracion": "commission_configuration_id",
        "base": "base_amount",
        "porcentaje": "percentage",
        "valor_comision": "commission_amount",
        "fecha": "date",
    },
    "waitlist_entries": {
        "id_turno": "queue_entry_id",
        "id_cliente": "client_id",
        "id_barbero": "barber_id",
        "id_cita": "appointment_id",
        "posicion": "position",
        "estado": "status",
    },
    "benefit_history": {
        "id_tarjeta": "loyalty_card_id",
        "tipo_beneficio": "benefit_type",
        "fecha_aplicacion": "applied_at",
    },
    "images": {"id_imagen": "image_id", "id_publicacion": "post_id", "imagen": "image"},
    "inventory_movements": {
        "id_insumo": "inventory_item_id",
        "tipo": "type",
        "cantidad": "quantity",
        "motivo": "reason",
        "registrado_por": "recorded_by",
        "id_cita": "appointment_id",
    },
    "payments": {
        "id_pago": "payment_id",
        "id_cita": "appointment_id",
        "monto": "amount",
        "metodo": "payment_method",
        "fecha_pago": "payment_date",
    },
    "appointment_reschedules": {
        "id_cita": "appointment_id",
        "id_barbero": "barber_id",
        "hora_original": "original_time",
        "hora_nueva": "new_time",
        "motivo": "reason",
    },
    "reviews": {
        "id_resena": "review_id",
        "id_cita": "appointment_id",
        "id_cliente": "client_id",
        "id_barbero": "barber_id",
        "cal_citacion": "appointment_rating",
        "cal_trato": "service_rating",
        "cal_resultado": "result_rating",
        "observaciones": "notes",
    },
    "waitlist_entry_services": {"id_turno": "queue_entry_id", "id_servicio": "service_id"},
    "profiles": {
        "id_perfil": "profile_id",
        "id_usuario": "user_id",
        "descripcion": "description",
        "foto": "photo",
    },
    "schedule_entries": {
        "id_agenda": "schedule_entry_id",
        "id_barbero": "barber_id",
        "fecha": "date",
        "hora": "time",
        "estado": "status",
    },
    "barber_services": {"id_barbero": "barber_id", "id_servicio": "service_id"},
    "schedule_entry_services": {"id_agenda": "schedule_entry_id", "id_servicio": "service_id"},
}


VALUE_RENAMES = {
    ("users", "role"): {
        "cliente": "client",
        "barbero": "barber",
    },
    ("appointments", "status"): {
        "Pendiente": "pending",
        "Confirmada": "confirmed",
        "Completada": "completed",
        "Cancelada": "cancelled",
        "Reprogramada": "rescheduled",
        "Reprogramado": "rescheduled",
    },
    ("schedule_entries", "status"): {
        "Pendiente": "pending",
        "Confirmada": "confirmed",
        "Completada": "completed",
        "Cancelada": "cancelled",
        "Reprogramada": "rescheduled",
        "Reprogramado": "rescheduled",
    },
    ("waitlist_entries", "status"): {
        "esperando": "waiting",
        "asignado": "assigned",
        "en_atencion": "in_service",
        "completado": "completed",
        "cancelado": "cancelled",
        "no_se_presento": "no_show",
    },
    ("availability_notices", "status"): {
        "pendiente": "pending",
        "aprobada": "approved",
        "rechazada": "rejected",
    },
    ("availability_notices", "type"): {
        "inasistencia": "no_show",
        "cancelacion_anticipada": "advance_cancellation",
        "otro": "other",
    },
    ("inventory_movements", "type"): {
        "entrada": "stock_in",
        "salida": "stock_out",
        "ajuste": "adjustment",
    },
    ("notifications", "type"): {
        "cita_nueva": "appointment_created",
        "cita_aprobada": "appointment_approved",
        "cita_cancelada": "appointment_cancelled",
        "fidelidad": "loyalty",
    },
    ("payments", "payment_method"): {"Efectivo": "Cash"},
    ("inventory_items", "unit"): {
        "unidad": "unit",
        "unidades": "units",
        "pieza": "piece",
        "piezas": "pieces",
        "paquete": "pack",
        "paquetes": "packs",
        "botella": "bottle",
        "botellas": "bottles",
        "litro": "liter",
        "litros": "liters",
        "gramo": "gram",
        "gramos": "grams",
        "kilogramo": "kilogram",
        "kilogramos": "kilograms",
    },
}


def _rename_columns(table_name: str, names: dict[str, str]) -> None:
    bind = op.get_bind()
    for old_name, new_name in names.items():
        columns = {column["name"]: column for column in sa.inspect(bind).get_columns(table_name)}
        column = columns[old_name]
        op.alter_column(
            table_name,
            old_name,
            new_column_name=new_name,
            existing_type=column["type"],
            existing_nullable=column["nullable"],
            existing_server_default=column["default"],
        )


def _rename_values(reverse: bool = False) -> None:
    bind = op.get_bind()
    for (table_name, column_name), values in VALUE_RENAMES.items():
        table = sa.table(table_name, sa.column(column_name))
        column = table.c[column_name]
        pairs = list(values.items())
        if reverse:
            pairs = [(english, spanish) for spanish, english in pairs]
        for old_value, new_value in pairs:
            bind.execute(
                table.update().where(column == old_value).values({column: new_value})
            )


def _rename_indexes(reverse: bool = False) -> None:
    indexes = (
        ("users", "ix_usuarios_email", "ix_users_email", ["email"], True),
        ("users", "ix_usuarios_usuario", "ix_users_username", ["username"], True),
        ("notifications", "ix_notificaciones_id_usuario", "ix_notifications_user_id", ["user_id"], False),
    )
    for table_name, old_name, new_name, columns, unique in indexes:
        if reverse:
            old_name, new_name = new_name, old_name
        op.drop_index(old_name, table_name=table_name)
        op.create_index(new_name, table_name, columns, unique=unique)


def upgrade() -> None:
    for old_name, new_name in TABLE_RENAMES:
        if old_name != new_name:
            op.rename_table(old_name, new_name)

    for table_name, columns in COLUMN_RENAMES.items():
        _rename_columns(table_name, columns)

    _rename_indexes()
    _rename_values()


def downgrade() -> None:
    _rename_values(reverse=True)
    _rename_indexes(reverse=True)

    for table_name, columns in reversed(tuple(COLUMN_RENAMES.items())):
        _rename_columns(table_name, {new: old for old, new in columns.items()})

    for old_name, new_name in reversed(TABLE_RENAMES):
        if old_name != new_name:
            op.rename_table(new_name, old_name)
