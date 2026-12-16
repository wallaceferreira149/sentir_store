import { zodResolver } from '@hookform/resolvers/zod'
import { useMutation } from '@tanstack/react-query'
import { CheckCircle2, Send } from 'lucide-react'
import { useState } from 'react'
import { Controller, useForm } from 'react-hook-form'
import { z } from 'zod'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import { ApiError } from '@/lib/api'
import { mascararTelefone } from '@/lib/format'
import { criarLead } from '@/features/leads/api'

const esquema = z.object({
  nome: z.string().trim().min(3, 'Informe seu nome completo'),
  telefone: z.string().refine((valor) => valor.replace(/\D/g, '').length === 11, 'Informe DDD + 9 dígitos'),
  cidade: z.string().trim().max(80, 'Cidade muito longa').optional(),
  consentimento: z
    .boolean()
    .refine((valor) => valor === true, 'É necessário aceitar a Política de Privacidade'),
  website: z.string().optional(),
})

type Formulario = z.infer<typeof esquema>

export function LeadForm() {
  const [enviado, setEnviado] = useState(false)
  const [erro, setErro] = useState<string | null>(null)

  const {
    register,
    control,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<Formulario>({
    resolver: zodResolver(esquema),
    defaultValues: { nome: '', telefone: '', cidade: '', consentimento: false, website: '' },
  })

  const envio = useMutation({
    mutationFn: criarLead,
    onSuccess: () => {
      setEnviado(true)
      setErro(null)
      reset()
    },
    onError: (falha) => {
      if (falha instanceof ApiError) {
        setErro(falha.message)
      } else {
        setErro('Não foi possível enviar agora. Tente novamente em instantes.')
      }
    },
  })

  if (enviado) {
    return (
      <div
        className="flex flex-col items-center gap-3 rounded-xl border border-primary/30 bg-accent/40 p-8 text-center"
        role="status"
        aria-live="polite"
      >
        <CheckCircle2 className="h-10 w-10 text-primary" />
        <p className="text-lg font-semibold">Recebemos seu contato!</p>
        <p className="max-w-sm text-sm text-muted-foreground">
          Em breve enviaremos os próximos catálogos pelo WhatsApp. Obrigada pelo interesse.
        </p>
        <Button variant="ghost" onClick={() => setEnviado(false)}>
          Enviar outro contato
        </Button>
      </div>
    )
  }

  return (
    <form className="space-y-4" noValidate onSubmit={handleSubmit((dados) => envio.mutate(dados))}>
      <div className="space-y-2">
        <Label htmlFor="lead-nome">Nome completo</Label>
        <Input id="lead-nome" autoComplete="name" placeholder="Maria Silva" {...register('nome')} />
        {errors.nome && <p className="text-sm text-destructive">{errors.nome.message}</p>}
      </div>

      <div className="grid gap-4 sm:grid-cols-2">
        <div className="space-y-2">
          <Label htmlFor="lead-telefone">WhatsApp</Label>
          <Controller
            control={control}
            name="telefone"
            render={({ field }) => (
              <Input
                id="lead-telefone"
                inputMode="tel"
                autoComplete="tel"
                placeholder="(61) 99999-0000"
                value={field.value}
                onBlur={field.onBlur}
                onChange={(evento) => field.onChange(mascararTelefone(evento.target.value))}
              />
            )}
          />
          {errors.telefone && <p className="text-sm text-destructive">{errors.telefone.message}</p>}
        </div>

        <div className="space-y-2">
          <Label htmlFor="lead-cidade">Cidade (opcional)</Label>
          <Input id="lead-cidade" autoComplete="address-level2" placeholder="Brasília" {...register('cidade')} />
          {errors.cidade && <p className="text-sm text-destructive">{errors.cidade.message}</p>}
        </div>
      </div>

      {/* Honeypot antispam: invisível para pessoas, atrativo para robôs. */}
      <div className="absolute -left-[9999px] h-0 w-0 overflow-hidden" aria-hidden="true">
        <label htmlFor="lead-website">Não preencha este campo</label>
        <input id="lead-website" tabIndex={-1} autoComplete="off" {...register('website')} />
      </div>

      <label className="flex items-start gap-3 rounded-md border border-border p-3 text-sm">
        <input type="checkbox" className="mt-0.5 h-4 w-4 accent-[var(--primary)]" {...register('consentimento')} />
        <span className="text-muted-foreground">
          Quero receber catálogos e contato da loja pelo WhatsApp, conforme a{' '}
          <a href="/privacidade" className="font-medium text-primary underline-offset-4 hover:underline">
            Política de Privacidade
          </a>
          .
        </span>
      </label>
      {errors.consentimento && <p className="text-sm text-destructive">{errors.consentimento.message}</p>}

      {erro && (
        <p className="rounded-md border border-destructive/30 bg-destructive/10 px-3 py-2 text-sm text-destructive" role="alert">
          {erro}
        </p>
      )}

      <Button type="submit" size="lg" className="w-full" disabled={envio.isPending}>
        <Send className="h-4 w-4" />
        {envio.isPending ? 'Enviando…' : 'Quero receber os catálogos'}
      </Button>
    </form>
  )
}
