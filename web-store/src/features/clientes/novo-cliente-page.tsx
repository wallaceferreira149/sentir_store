import { zodResolver } from '@hookform/resolvers/zod'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { Link } from '@tanstack/react-router'
import { ArrowLeft, Check, Copy, MessageCircle } from 'lucide-react'
import { useState } from 'react'
import { Controller, useForm } from 'react-hook-form'
import { z } from 'zod'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { ApiError } from '@/lib/api'
import { mascararTelefone } from '@/lib/format'
import { criarCliente, type ClienteDetalhe } from './api'

const esquema = z.object({
  nome: z.string().trim().min(3, 'Informe o nome completo'),
  telefone: z
    .string()
    .refine((valor) => valor.replace(/\D/g, '').length === 11, 'Informe DDD + 9 dígitos'),
  consentimento: z.boolean().refine((valor) => valor === true, 'É necessário registrar o consentimento LGPD'),
})

type Formulario = z.infer<typeof esquema>

export function NovoClientePage() {
  const queryClient = useQueryClient()
  const [criada, setCriada] = useState<ClienteDetalhe | null>(null)
  const [copiado, setCopiado] = useState(false)
  const [erro, setErro] = useState<string | null>(null)

  const {
    register,
    control,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<Formulario>({
    resolver: zodResolver(esquema),
    defaultValues: { nome: '', telefone: '', consentimento: false },
  })

  const criacao = useMutation({
    mutationFn: criarCliente,
    onSuccess: (dados) => {
      setCriada(dados)
      setErro(null)
      reset()
      void queryClient.invalidateQueries({ queryKey: ['clientes'] })
    },
    onError: (falha) => {
      if (falha instanceof ApiError) {
        setErro(falha.message)
      } else {
        setErro('Não foi possível cadastrar a cliente. Tente novamente.')
      }
    },
  })

  async function copiarCodigo() {
    if (!criada?.codigoAcesso) return
    await navigator.clipboard.writeText(criada.codigoAcesso)
    setCopiado(true)
    setTimeout(() => setCopiado(false), 2000)
  }

  if (criada?.codigoAcesso) {
    const digitos = criada.telefone.replace(/\D/g, '')
    const mensagem = `Oi, ${criada.nome}! Aqui é da Renata Store. Seu código de acesso é ${criada.codigoAcesso}. Abra o link do catálogo e informe seu telefone e este código.`
    const whatsapp = `https://wa.me/${digitos}?text=${encodeURIComponent(mensagem)}`

    return (
      <div className="mx-auto max-w-xl space-y-6">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight">Cliente cadastrada</h1>
          <p className="text-sm text-muted-foreground">Guarde o código abaixo: ele não será exibido novamente.</p>
        </div>

        <Card>
          <CardHeader>
            <CardTitle>{criada.nome}</CardTitle>
            <CardDescription>{criada.telefone}</CardDescription>
          </CardHeader>
          <CardContent className="space-y-4">
            <div className="rounded-lg border border-dashed border-primary/40 bg-accent/40 p-6 text-center">
              <p className="text-xs uppercase tracking-wide text-muted-foreground">Código de acesso</p>
              <p className="mt-2 font-mono text-3xl font-semibold tracking-[0.3em]">{criada.codigoAcesso}</p>
            </div>

            <div className="flex flex-col gap-2 sm:flex-row">
              <Button variant="outline" className="flex-1" onClick={copiarCodigo}>
                {copiado ? <Check className="h-4 w-4" /> : <Copy className="h-4 w-4" />}
                {copiado ? 'Copiado' : 'Copiar código'}
              </Button>
              <a
                href={whatsapp}
                target="_blank"
                rel="noreferrer"
                className="inline-flex h-10 flex-1 items-center justify-center gap-2 rounded-md bg-primary px-4 text-sm font-medium text-primary-foreground transition-colors hover:bg-primary/90"
              >
                <MessageCircle className="h-4 w-4" />
                Enviar por WhatsApp
              </a>
            </div>

            <div className="flex flex-col gap-2 sm:flex-row">
              <Button variant="ghost" className="flex-1" onClick={() => setCriada(null)}>
                Cadastrar outra cliente
              </Button>
              <Link
                to="/clientes"
                className="inline-flex h-10 flex-1 items-center justify-center rounded-md border border-input bg-card px-4 text-sm font-medium hover:bg-muted"
              >
                Ver lista de clientes
              </Link>
            </div>
          </CardContent>
        </Card>
      </div>
    )
  }

  return (
    <div className="mx-auto max-w-xl space-y-6">
      <div className="space-y-1">
        <Link to="/clientes" className="inline-flex items-center gap-1 text-sm text-muted-foreground hover:text-foreground">
          <ArrowLeft className="h-4 w-4" />
          Voltar para clientes
        </Link>
        <h1 className="text-2xl font-semibold tracking-tight">Nova cliente</h1>
        <p className="text-sm text-muted-foreground">
          O código de acesso é gerado automaticamente e aparece apenas uma vez.
        </p>
      </div>

      <Card>
        <CardContent className="p-6">
          <form
            className="space-y-4"
            noValidate
            onSubmit={handleSubmit((dados) => criacao.mutate(dados))}
          >
            <div className="space-y-2">
              <Label htmlFor="nome">Nome completo</Label>
              <Input id="nome" placeholder="Maria Silva" autoComplete="name" {...register('nome')} />
              {errors.nome && <p className="text-sm text-destructive">{errors.nome.message}</p>}
            </div>

            <div className="space-y-2">
              <Label htmlFor="telefone">Celular (WhatsApp)</Label>
              <Controller
                control={control}
                name="telefone"
                render={({ field }) => (
                  <Input
                    id="telefone"
                    inputMode="tel"
                    placeholder="(61) 99999-0000"
                    value={field.value}
                    onBlur={field.onBlur}
                    onChange={(evento) => field.onChange(mascararTelefone(evento.target.value))}
                  />
                )}
              />
              {errors.telefone && <p className="text-sm text-destructive">{errors.telefone.message}</p>}
            </div>

            <label className="flex items-start gap-3 rounded-md border border-border p-3 text-sm">
              <input type="checkbox" className="mt-0.5 h-4 w-4 accent-[var(--primary)]" {...register('consentimento')} />
              <span className="text-muted-foreground">
                A cliente autorizou o uso dos dados para pedidos, cobrança e entrega, conforme a{' '}
                <a href="/privacidade" className="font-medium text-primary underline-offset-4 hover:underline">
                  Política de Privacidade
                </a>
                .
              </span>
            </label>
            {errors.consentimento && <p className="text-sm text-destructive">{errors.consentimento.message}</p>}

            {erro && (
              <p className="rounded-md border border-destructive/30 bg-destructive/10 px-3 py-2 text-sm text-destructive">
                {erro}
              </p>
            )}

            <Button type="submit" className="w-full" disabled={criacao.isPending}>
              {criacao.isPending ? 'Cadastrando…' : 'Cadastrar e gerar código'}
            </Button>
          </form>
        </CardContent>
      </Card>
    </div>
  )
}
