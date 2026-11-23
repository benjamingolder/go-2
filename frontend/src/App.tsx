import { ThemeProvider } from "@/providers/theme-provider"
import { SonnerProvider } from "@/providers/sonner-provider"
import { RouterProvider } from "react-router-dom"
import { router } from "@/router"

export default function App() {
  return (
    <ThemeProvider>
      <SonnerProvider>
        <RouterProvider router={router} />
      </SonnerProvider>
    </ThemeProvider>
  )
}