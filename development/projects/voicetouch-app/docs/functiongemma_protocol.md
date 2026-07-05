# FunctionGemma Prompt Protocol

This document defines the runtime and fine-tune contract for FunctionGemma in VoiceTouch.
Use this format consistently for both inference and dataset labels.

## Goals

- Keep one stable prompt/call protocol for normal and cursor modes.
- Keep tool declarations machine-readable and enum-aware.
- Keep parser-compatible model output (`call:tool_name{...}`).

## Prompt Envelope

Prompt is built as plain text with explicit turns and FunctionGemma control tokens.

```text
<bos><start_of_turn>developer
{system_prompt}
You are a model that can do function calling with the following functions
<start_function_declaration>declaration:open_app{description:<escape>Open an app by name.<escape>,parameters:{properties:{name:{description:<escape>App name<escape>,type:<escape>STRING<escape>}},required:[<escape>name<escape>],type:<escape>OBJECT<escape>}}<end_function_declaration>
...
<end_of_turn>
<start_of_turn>user
{optional_screen_context_for_normal_mode}
{user_text}
<end_of_turn>
<start_of_turn>model
```

## Tool Call Output (expected from model)

Model should emit one or more tool calls in canonical FunctionGemma form:

```text
<start_function_call>call:open_app{name:Telegram}<end_function_call>
```

Multiple calls:

```text
<start_function_call>call:enable_cursor{}<end_function_call>
<start_function_call>call:cursor_move{direction:right,distance:small}<end_function_call>
```

## Mode-specific Context

### Normal mode

Inject screen context before user text:

```text
<screen_context>
package=com.example.app
activity=.MainActivity
[1] Button "Continue"
[2] Edit Text "Email" (empty)
</screen_context>
```

Source: `ScreenSnapshot.toCompactText()` with truncation limits.

### Cursor mode

Do not inject element list. Optional lightweight cursor state is allowed:

```text
<cursor_context>
mode=cursor
</cursor_context>
```

## Dataset Requirements

- Dataset labels must use the same `call:name{...}` surface.
- Tool args must match runtime schema and enum values.
- No mixed protocol (avoid JSON-only call objects in labels unless backward-compat tests explicitly require them).
