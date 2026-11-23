export type Vehicle = {
  id: string
  make: string
  model: string
  seats: number
  doors: number
  transmission: string
  licensePlate: string
  payloadCapacity: number
  cargoVolume: number
  fuelType: "PETROL" | "DIESEL" | "ELECTRIC" | "HYBRID"
  status: "AVAILABLE" | "RENTED" | "MAINTENANCE"
}

export type Reservation = {
  id: string
  reservationNumber: string
  startDateTime: string
  endDateTime: string
  status: "PROVISIONAL" | "CONFIRMED" | "ACTIVE" | "COMPLETED" | "CANCELLED"
  vehicle: Vehicle
  employeeId: string
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(path, {
    ...init,
    headers: { "Content-Type": "application/json" },
  })

  if (!response.ok) {
    let message = `Die Anfrage ist fehlgeschlagen (${response.status}).`
    if (response.headers.get("content-type")?.includes("json")) {
      const problem: { detail?: string } = await response.json()
      message = problem.detail ?? message
    }
    throw new Error(message)
  }
  return response.json() as Promise<T>
}

export const api = {
  vehicles: () => request<Vehicle[]>("/api/vehicles"),
  reservations: () => request<Reservation[]>("/api/reservations/mine"),
  reserve: (vehicleId: string, startDateTime: string, endDateTime: string) =>
    request<Reservation>("/api/reservations", {
      method: "POST",
      body: JSON.stringify({ vehicleId, startDateTime, endDateTime }),
    }),
  reservationAction: (id: string, action: "cancel" | "pickup" | "return") =>
    request<Reservation>(`/api/reservations/${encodeURIComponent(id)}/${action}`, {
      method: "PATCH",
    }),
}
