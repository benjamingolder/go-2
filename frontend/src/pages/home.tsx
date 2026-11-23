import { useCallback, useEffect, useRef, useState } from "react"
import { toast } from "sonner"
import { api, type Reservation, type Vehicle } from "@/lib/api"

const dateTimeInput = (date: Date) => {
  const local = new Date(date.getTime() - date.getTimezoneOffset() * 60_000)
  return local.toISOString().slice(0, 16)
}

const formatDateTime = (value: string) =>
  new Intl.DateTimeFormat("de-CH", { dateStyle: "medium", timeStyle: "short" })
    .format(new Date(value))

const statusLabel: Record<Reservation["status"], string> = {
  PROVISIONAL: "Provisorisch",
  CONFIRMED: "Bestätigt",
  ACTIVE: "In Benutzung",
  COMPLETED: "Abgeschlossen",
  CANCELLED: "Storniert",
}

const fuelLabel: Record<Vehicle["fuelType"], string> = {
  PETROL: "Benzin",
  DIESEL: "Diesel",
  ELECTRIC: "Elektro",
  HYBRID: "Hybrid",
}

type LoadState<T> = {
  data: T[]
  loading: boolean
  error: string | null
}

const errorMessage = (error: unknown) =>
  error instanceof Error ? error.message : "Ein unbekannter Fehler ist aufgetreten."

export default function HomePage() {
  const [vehicleId, setVehicleId] = useState("")
  const [startDateTime, setStartDateTime] = useState(() => dateTimeInput(new Date(Date.now() + 3_600_000)))
  const [endDateTime, setEndDateTime] = useState(() => dateTimeInput(new Date(Date.now() + 7_200_000)))
  const [vehicles, setVehicles] = useState<LoadState<Vehicle>>({ data: [], loading: true, error: null })
  const [reservations, setReservations] = useState<LoadState<Reservation>>({ data: [], loading: true, error: null })
  const [reserving, setReserving] = useState(false)
  const [actionPending, setActionPending] = useState(false)
  const loadVersion = useRef(0)

  const refresh = useCallback(async () => {
    const version = ++loadVersion.current
    await Promise.all([
      api.vehicles().then(
        (data) => {
          if (version === loadVersion.current) setVehicles({ data, loading: false, error: null })
        },
        (error: unknown) => {
          if (version === loadVersion.current) {
            setVehicles((previous) => ({ ...previous, loading: false, error: errorMessage(error) }))
          }
        },
      ),
      api.reservations().then(
        (data) => {
          if (version === loadVersion.current) setReservations({ data, loading: false, error: null })
        },
        (error: unknown) => {
          if (version === loadVersion.current) {
            setReservations((previous) => ({ ...previous, loading: false, error: errorMessage(error) }))
          }
        },
      ),
    ])
  }, [])

  useEffect(() => {
    const currentLoad = loadVersion
    void refresh()
    return () => { currentLoad.current++ }
  }, [refresh])

  const availableVehicles = vehicles.data.filter((vehicle) => vehicle.status === "AVAILABLE")

  const submitReservation = async (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    if (!vehicleId || new Date(startDateTime) >= new Date(endDateTime)) {
      toast.error("Bitte Fahrzeug und einen gültigen Zeitraum auswählen.")
      return
    }
    setReserving(true)
    try {
      await api.reserve(vehicleId, startDateTime, endDateTime)
      toast.success("Fahrzeug reserviert und automatisch bestätigt.")
      await refresh()
    } catch (error) {
      toast.error(errorMessage(error))
    } finally {
      setReserving(false)
    }
  }

  const performAction = async (id: string, action: "cancel" | "pickup" | "return") => {
    setActionPending(true)
    try {
      await api.reservationAction(id, action)
      toast.success({
        cancel: "Reservierung storniert.",
        pickup: "Fahrzeug übernommen.",
        return: "Fahrzeug zurückgegeben.",
      }[action])
      await refresh()
    } catch (error) {
      toast.error(errorMessage(error))
    } finally {
      setActionPending(false)
    }
  }

  return (
    <div className="min-h-dvh bg-slate-50 text-slate-900">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-5xl items-center justify-between gap-4 px-5 py-4">
          <h1 className="text-xl font-semibold">GO – Fahrzeugreservation</h1>
          <span className="text-sm text-slate-500">Lokale Demo</span>
        </div>
      </header>

      <main className="mx-auto max-w-5xl space-y-8 px-5 py-8">
        <div className="grid gap-8 md:grid-cols-2">
          <section aria-labelledby="vehicles-heading">
            <div className="mb-4 flex items-end justify-between gap-4">
              <h2 id="vehicles-heading" className="text-lg font-semibold">Fahrzeuge</h2>
              <button
                type="button"
                onClick={() => void refresh()}
                className="rounded border border-slate-300 bg-white px-3 py-2 text-sm hover:bg-slate-100"
              >
                Aktualisieren
              </button>
            </div>
            {vehicles.loading ? (
              <LoadingMessage />
            ) : vehicles.error ? (
              <ErrorMessage message={vehicles.error} />
            ) : (
              <div className="space-y-2">
                {vehicles.data.map((vehicle) => (
                  <VehicleCard
                    key={vehicle.id}
                    vehicle={vehicle}
                    selected={vehicleId === vehicle.id}
                    onSelect={() => setVehicleId(vehicle.id)}
                  />
                ))}
                {vehicles.data.length === 0 && (
                  <p className="text-sm text-slate-600">Keine Fahrzeuge vorhanden.</p>
                )}
              </div>
            )}
          </section>

          <section aria-labelledby="reserve-heading">
            <h2 id="reserve-heading" className="mb-4 text-lg font-semibold">Fahrzeug reservieren</h2>
            <form className="space-y-4 rounded border border-slate-200 bg-white p-5" onSubmit={(event) => void submitReservation(event)}>
              <label className="block text-sm font-medium">
                Fahrzeug
                <select
                  required
                  value={vehicleId}
                  onChange={(event) => setVehicleId(event.target.value)}
                  className="mt-1.5 w-full rounded border border-slate-300 bg-white px-3 py-2 text-sm"
                >
                  <option value="">Fahrzeug auswählen</option>
                  {availableVehicles.map((vehicle) => (
                    <option key={vehicle.id} value={vehicle.id}>
                      {vehicle.make} {vehicle.model} · {vehicle.licensePlate}
                    </option>
                  ))}
                </select>
              </label>
              <label className="block text-sm font-medium">
                Von
                <input
                  required
                  type="datetime-local"
                  value={startDateTime}
                  onChange={(event) => setStartDateTime(event.target.value)}
                  className="mt-1.5 w-full rounded border border-slate-300 px-3 py-2 text-sm"
                />
              </label>
              <label className="block text-sm font-medium">
                Bis
                <input
                  required
                  type="datetime-local"
                  min={startDateTime}
                  value={endDateTime}
                  onChange={(event) => setEndDateTime(event.target.value)}
                  className="mt-1.5 w-full rounded border border-slate-300 px-3 py-2 text-sm"
                />
              </label>
              <button
                type="submit"
                disabled={!availableVehicles.length || reserving}
                className="w-full rounded bg-emerald-700 px-4 py-2 text-sm font-semibold text-white hover:bg-emerald-800 disabled:cursor-not-allowed disabled:opacity-50"
              >
                {reserving ? "Wird reserviert …" : "Reservieren"}
              </button>
              <p className="text-sm text-slate-600">Wenn das Fahrzeug im gewählten Zeitraum frei ist, wird die Reservierung sofort bestätigt.</p>
            </form>
          </section>
        </div>

        <section aria-labelledby="reservations-heading">
          <h2 id="reservations-heading" className="mb-4 text-lg font-semibold">Meine Reservierungen</h2>
          {reservations.loading ? (
            <LoadingMessage />
          ) : reservations.error ? (
            <ErrorMessage message={reservations.error} />
          ) : reservations.data.length === 0 ? (
            <div className="rounded border border-slate-200 bg-white p-5 text-sm text-slate-600">
              Noch keine Reservierungen vorhanden.
            </div>
          ) : (
            <div className="space-y-3">
              {reservations.data.map((reservation) => (
                <ReservationRow
                  key={reservation.id}
                  reservation={reservation}
                  busy={actionPending}
                  onAction={(action) => void performAction(reservation.id, action)}
                />
              ))}
            </div>
          )}
        </section>
      </main>
    </div>
  )
}

function VehicleCard({ vehicle, selected, onSelect }: {
  vehicle: Vehicle
  selected: boolean
  onSelect: () => void
}) {
  const available = vehicle.status === "AVAILABLE"
  return (
    <button
      type="button"
      onClick={onSelect}
      disabled={!available}
      aria-pressed={selected}
      className={`w-full rounded border bg-white p-4 text-left disabled:cursor-not-allowed disabled:opacity-60 ${
        selected ? "border-emerald-700 ring-1 ring-emerald-700" : "border-slate-200 hover:border-slate-400"
      }`}
    >
      <div className="flex flex-wrap items-baseline justify-between gap-2">
        <span className="font-semibold">{vehicle.make} {vehicle.model}</span>
        <span className={`text-sm ${available ? "text-emerald-800" : "text-slate-600"}`}>
          {available ? "Verfügbar" : vehicle.status === "RENTED" ? "Vermietet" : "In Wartung"}
        </span>
      </div>
      <p className="mt-1 text-sm text-slate-500">{vehicle.licensePlate} · {vehicle.transmission}</p>
      <p className="mt-1 text-sm text-slate-600">
        {vehicle.seats} Sitze · {fuelLabel[vehicle.fuelType]} · {vehicle.cargoVolume} l Kofferraum
      </p>
    </button>
  )
}

function ReservationRow({ reservation, busy, onAction }: {
  reservation: Reservation
  busy: boolean
  onAction: (action: "cancel" | "pickup" | "return") => void
}) {
  const actions: { key: "cancel" | "pickup" | "return"; label: string }[] = []
  if (reservation.status === "CONFIRMED") {
    actions.push({ key: "pickup", label: "Übernehmen" }, { key: "cancel", label: "Stornieren" })
  } else if (reservation.status === "ACTIVE") {
    actions.push({ key: "return", label: "Zurückgeben" })
  } else if (reservation.status === "PROVISIONAL") {
    actions.push({ key: "cancel", label: "Stornieren" })
  }

  return (
    <article className="flex flex-col gap-4 rounded border border-slate-200 bg-white p-4 sm:flex-row sm:items-center sm:justify-between">
      <div>
        <div className="flex flex-wrap items-center gap-2">
          <h3 className="font-semibold">{reservation.vehicle.make} {reservation.vehicle.model}</h3>
          <span className="text-sm text-slate-600">
            {statusLabel[reservation.status]}
          </span>
        </div>
        <p className="mt-1 text-sm text-slate-500">
          {reservation.reservationNumber} · {reservation.vehicle.licensePlate}
        </p>
        <p className="mt-2 text-sm text-slate-700">
          {formatDateTime(reservation.startDateTime)} <span className="px-1 text-slate-400">bis</span>
          {formatDateTime(reservation.endDateTime)}
        </p>
      </div>
      {actions.length > 0 && (
        <div className="flex flex-wrap gap-2">
          {actions.map((action) => (
            <button
              key={action.key}
              type="button"
              disabled={busy}
              onClick={() => onAction(action.key)}
              className={`rounded border px-3 py-2 text-sm font-medium disabled:opacity-50 ${
                action.key === "cancel"
                  ? "border-slate-200 text-slate-600 hover:bg-slate-50"
                  : "border-emerald-700 bg-emerald-700 text-white hover:bg-emerald-800"
              }`}
            >
              {action.label}
            </button>
          ))}
        </div>
      )}
    </article>
  )
}

function LoadingMessage() {
  return <div role="status" className="rounded border border-slate-200 bg-white p-4 text-sm text-slate-600">
    Daten werden geladen …
  </div>
}

function ErrorMessage({ message }: { message: string }) {
  return <div role="alert" className="rounded border border-red-200 bg-red-50 p-4 text-sm text-red-800">
    Verbindung fehlgeschlagen: {message}
  </div>
}
