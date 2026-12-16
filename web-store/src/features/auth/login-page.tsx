import { zodResolver } from '@hookform/resolvers/zod'
import { useNavigate } from '@tanstack/react-router'
import { Shirt } from 'lucide-react'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { ApiError, login } from '@/lib/api'

const esquema = z.object({
  email: z.string().min(1, 'Informe o e-mail').email('Informe um e-mail válido'),
  senha: z.string().min(1, 'Informe a senha'),
})

type Formulario = z.infer<typeof esquema>

export function LoginPage() {
  const navigate = useNavigate()
  const [erro, setErro] = useState<string | null>(null)
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<Formulario>({ resolver: zodResolver(esquema), defaultValues: { email: '', senha: '' } })

  async function entrar(dados: Formulario) {
    setErro(null)
    try {
      await login(dados.email, dados.senha)
      await navigate({ to: '/painel' })
    } catch (falha) {
      if (falha instanceof ApiError) {
        setErro(falha.status === 423 ? falha.message : 'E-mail ou senha incorretos.')
      } else {
        setErro('Não foi possível conectar ao servidor. Tente novamente.')
      }
    }
  }

  return (
    <div className="grid min-h-screen md:grid-cols-2">
      <div className="hidden flex-col justify-between bg-primary p-10 text-primary-foreground md:flex">
        <div className="flex items-center gap-2">
          <Shirt className="h-6 w-6" />
          <span className="text-lg font-semibold">Renata Store</span>
        </div>
        <div className="space-y-3">
          <h1 className="text-3xl font-semibold leading-tight">
            Catálogos, pedidos e margem no mesmo lugar.
          </h1>
          <p className="max-w-md text-primary-foreground/80">
            Selecione peças com as clientes, feche pedidos com as fábricas e acompanhe cada real
            que entra e sai.
          </p>
        </div>
        <p className="text-sm text-primary-foreground/60">Brasília · atendimento local</p>
      </div>

      <div className="flex items-center justify-center p-6">
        <Card className="w-full max-w-md">
          <CardHeader>
            <CardTitle>Entrar</CardTitle>
            <CardDescription>Acesse com o e-mail e a senha da loja.</CardDescription>
          </CardHeader>
          <CardContent>
            <form className="space-y-4" onSubmit={handleSubmit(entrar)} noValidate>
              <div className="space-y-2">
                <Label htmlFor="email">E-mail</Label>
                <Input id="email" type="email" autoComplete="email" placeholder="voce@loja.com" {...register('email')} />
                {errors.email && <p className="text-sm text-destructive">{errors.email.message}</p>}
              </div>

              <div className="space-y-2">
                <Label htmlFor="senha">Senha</Label>
                <Input id="senha" type="password" autoComplete="current-password" {...register('senha')} />
                {errors.senha && <p className="text-sm text-destructive">{errors.senha.message}</p>}
              </div>

              {erro && (
                <p className="rounded-md border border-destructive/30 bg-destructive/10 px-3 py-2 text-sm text-destructive">
                  {erro}
                </p>
              )}

              <Button type="submit" className="w-full" disabled={isSubmitting}>
                {isSubmitting ? 'Entrando…' : 'Entrar'}
              </Button>
            </form>
          </CardContent>
        </Card>
      </div>
    </div>
  )
}
