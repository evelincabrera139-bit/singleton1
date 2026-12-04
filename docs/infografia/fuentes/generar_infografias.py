"""
generar_infografias.py — Genera docs/infografia_patron.png (patrón Singleton) en formato IMAGEN.

Flujo:
  1. Lee el contenido de cada patrón desde ``contenido.json``.
  2. Arma el póster HTML del patrón usando las fotografías
     reales de ``docs/infografia/fotos`` y el diagrama ``docs/uml/diagrama-clases.svg``.
  3. Toma una captura con Chrome/Chromium sin interfaz (headless) y recorta el
     sobrante, dejando ``docs/infografia_patron.png`` de 1200 px de ancho.

Uso (desde la raíz del proyecto):
    python3 docs/infografia/fuentes/generar_infografias.py

Requisitos: Python 3 con Pillow y Google Chrome o Chromium instalados.
Todo funciona sin conexión: fotos, diagramas y tipografías son locales.
"""
import html
import json
import pathlib
import shutil
import subprocess
import sys

from PIL import Image

# --- Rutas -------------------------------------------------------------------
CARPETA_FUENTES = pathlib.Path(__file__).resolve().parent          # docs/infografia/fuentes
CARPETA_INFOGRAFIAS = CARPETA_FUENTES.parent                         # docs/infografia
CARPETA_DOCS = CARPETA_INFOGRAFIAS.parent                             # docs
CONTENIDO = json.loads((CARPETA_FUENTES / "contenido.json").read_text(encoding="utf-8"))
ANCHO = 1200            # ancho final de cada infografía, en píxeles
ALTO_MAXIMO = 9000      # alto de la ventana de captura (luego se recorta)

# --- Estilos del póster ------------------------------------------------------
# Paleta de cafetería: espresso, crema y rojo cereza. Tipografías instaladas
# localmente (Lora para títulos, Inter para texto, DejaVu Sans Mono para código).
CSS = """
:root{--esp:#2a170d;--cafe:#6b4226;--crema:#f4e9da;--papel:#fffaf3;--cereza:#b3262b;--gris:#6d5f55}
*{box-sizing:border-box;margin:0}
html,body{background:#fffaf3;width:1200px}
body{color:#20140c;font:19px/1.5 Inter,"DejaVu Sans",sans-serif}
.hero{position:relative;height:560px;overflow:hidden;background:var(--esp)}
.hero img{width:100%;height:100%;object-fit:cover;display:block}
.hero .velo{position:absolute;inset:0;background:linear-gradient(180deg,#0000 25%,#140904f0 100%)}
.hero .txt{position:absolute;left:56px;right:56px;bottom:44px;color:#fff}
.marca{font:700 15px Inter;letter-spacing:.06em;color:#f2c98c}
h1{font:700 92px/1 Lora,Georgia,serif;margin:10px 0 8px}
.sub{font:italic 28px/1.3 Lora,Georgia,serif;opacity:.92}
.def{background:var(--cereza);color:#fff;padding:40px 56px;font:500 30px/1.4 Lora,Georgia,serif}
.def small{display:block;font:700 15px Inter;letter-spacing:.06em;opacity:.85;margin-bottom:12px}
.band{padding:40px 56px}
h2{font:700 36px/1.15 Lora,Georgia,serif;color:var(--cafe);margin-bottom:18px}
.analogia{font:italic 26px/1.45 Lora,Georgia,serif;color:var(--esp);border-left:8px solid var(--cereza);padding-left:24px}
.galeria{display:grid;gap:18px}
.galeria figure{position:relative;border-radius:18px;overflow:hidden;height:340px;background:var(--esp)}
.galeria img{width:100%;height:100%;object-fit:cover;display:block}
.galeria figcaption{position:absolute;left:0;right:0;bottom:0;padding:14px 18px;background:#1a0d06d9;color:#fff;font:600 17px/1.35 Inter}
.dos{display:grid;grid-template-columns:1fr 1fr;gap:24px}
.tarjeta{background:var(--crema);border-radius:18px;padding:26px 28px}
.tarjeta h3{font:700 16px Inter;letter-spacing:.05em;color:var(--cereza);margin-bottom:8px}
.roles{display:grid;grid-template-columns:repeat(auto-fit,minmax(340px,1fr));gap:16px}
.rol{border:2px solid var(--cafe);border-radius:14px;padding:16px 20px;background:#fff}
.rol .n{font:700 14px Inter;letter-spacing:.04em;color:var(--cereza)}
.rol code{display:block;font:700 17px/1.4 "DejaVu Sans Mono",monospace;color:var(--esp);margin:6px 0}
.rol p{font-size:17px;color:var(--gris)}
.uml{background:#fff;border:1px solid #d8c6b1;border-radius:16px;padding:18px;text-align:center}
.uml img{max-width:100%;max-height:900px}
.mas{border-top:8px solid #3f7d4e}.menos{border-top:8px solid var(--cereza)}
ul{padding-left:24px}li{margin:8px 0}
pre{background:var(--esp);color:#f7e6cf;border-radius:16px;padding:24px 28px;font:16px/1.55 "DejaVu Sans Mono",monospace;white-space:pre-wrap}
.cuando{background:var(--esp);color:var(--crema);font:500 25px/1.5 Lora,Georgia,serif}
.cuando h2{color:#f2c98c}
.marcas{list-style:none;padding:0;margin-top:12px}.marcas li{display:flex;gap:10px;margin:7px 0;font-size:18px}
.marcas .ok,.marcas .no{flex:none;width:26px;height:26px;border-radius:7px;color:#fff;font:900 17px "DejaVu Sans";display:flex;align-items:center;justify-content:center}
.marcas .ok{background:#3f7d4e}.marcas .no{background:var(--cereza);border-radius:50%}
.cuando .marcas li{font:500 22px/1.4 Lora,Georgia,serif;color:var(--crema)}
.def .objetivo{display:block;margin-top:16px;padding-top:14px;border-top:2px solid #ffffff55;font:500 24px/1.4 Lora,Georgia,serif}
.def .objetivo b{color:#ffe1a8}
.consola{background:#eef3ff;border:2px solid #9fb6ea;border-radius:14px;padding:14px 18px;margin-top:14px}
.consola h3{font:700 16px Inter;letter-spacing:.05em;color:#1f4fa8;margin-bottom:6px}
.consola pre{background:none;color:#1d2433;padding:0;font:700 14.5px/1.6 "DejaVu Sans Mono",monospace;white-space:pre-wrap}
.apps{display:grid;grid-template-columns:1fr 1fr;gap:14px}
.apps .tarjeta b{color:var(--cafe)}
.resumen{background:var(--cereza);color:#fff;text-align:center;font:700 26px/1.4 Lora,Georgia,serif;padding:30px 56px}
.resumen small{display:block;font:700 15px Inter;letter-spacing:.06em;opacity:.85;margin-bottom:8px}
.pasos{display:grid;grid-template-columns:repeat(5,1fr);gap:14px}
.paso{background:#fff;border:2px solid var(--cafe);border-radius:16px;padding:18px 16px;position:relative}
.paso .num{width:44px;height:44px;border-radius:50%;background:var(--cereza);color:#fff;font:700 22px Lora,serif;display:flex;align-items:center;justify-content:center;margin-bottom:10px}
.paso h3{font:700 18px/1.25 Lora,serif;color:var(--esp);margin-bottom:6px}
.paso p{font-size:15px;line-height:1.4;color:var(--gris)}
table.copias{width:100%;border-collapse:collapse;background:#fff;border-radius:14px;overflow:hidden;font-size:17px}
table.copias th{background:var(--cafe);color:#fff;text-align:left;padding:12px 16px;font:700 15px Inter}
table.copias td{padding:11px 16px;border-bottom:1px solid #eadccb}
table.copias td.prof{color:var(--cereza);font-weight:700}
table.copias code{font:600 15px "DejaVu Sans Mono",monospace}
.pie{padding:22px 56px 30px;background:var(--crema);font-size:14px;line-height:1.5;color:var(--gris)}
.pie b{color:var(--esp)}
.grid{display:grid;grid-template-columns:1fr 1fr;gap:22px}
.card{background:#fff;border-radius:18px;overflow:hidden;border:1px solid #d8c6b1}
.card img{width:100%;height:230px;object-fit:cover;display:block}
.card .tx{padding:18px 22px}
.card h3{font:700 30px Lora,serif;color:var(--cafe)}
.card p{font-size:17px;color:var(--gris);margin-top:6px}
.card .es{font:italic 18px Lora,serif;color:var(--cereza)}
"""


def texto(cadena):
    """Escapa HTML y convierte **negritas** de Markdown; quita `comillas` y *cursivas*."""
    partes = html.escape(cadena).split("**")
    resultado = "".join(f"<b>{p}</b>" if i % 2 else p for i, p in enumerate(partes))
    return resultado.replace("`", "").replace("*", "")


def ruta_foto(nombre):
    """Ruta (URI de archivo) de una fotografía local."""
    return (CARPETA_INFOGRAFIAS / "fotos" / nombre).as_uri()


def marcas(items, clase):
    """Lista con palomitas (ok) o tachas (no), como en la infografía de referencia."""
    simbolo = "✓" if clase == "ok" else "✕"
    return '<ul class="marcas">' + "".join(f'<li><span class="{clase}">{simbolo}</span><span>{html.escape(t)}</span></li>' for t in items) + "</ul>"


def pie_creditos(nombres):
    """Línea de créditos de las fotografías usadas en un póster."""
    vistos, lineas = set(), []
    for nombre in nombres:
        if nombre in vistos:
            continue
        vistos.add(nombre)
        c = CONTENIDO["creditos"][nombre]
        lineas.append(f"{html.escape(c['descripcion'])}: <b>{html.escape(c['autor'])}</b> ({html.escape(c['licencia'])})")
    return "Fotografías reales — " + " · ".join(lineas) + ". Fuentes completas en docs/infografia/fotos/CREDITOS.md."


def documento(titulo, cuerpo):
    """Envuelve el cuerpo en un documento HTML completo."""
    return (f'<!DOCTYPE html><html lang="es"><head><meta charset="utf-8"><title>{html.escape(titulo)}</title>'
            f"<style>{CSS}</style></head><body>{cuerpo}</body></html>")


def poster_patron(clave, p):
    """Construye el HTML del póster de un patrón."""
    galeria = p["galeria"]
    columnas = "1fr" if len(galeria) == 1 else " ".join(["1fr"] * len(galeria))
    alto = 420 if len(galeria) == 1 else 340
    h = [f'<header class="hero"><img src="{ruta_foto(p["foto_principal"])}"><div class="velo"></div>'
         f'<div class="txt"><div class="marca">CAFETERÍA THE BEAR · PATRONES DE DISEÑO · CREACIONAL GoF</div>'
         f'<h1>{html.escape(p["titulo"])}</h1><div class="sub">{html.escape(p["es"])} · {html.escape(p["cu"])}</div></div></header>',
         f'<section class="def"><small>DEFINICIÓN CONCEPTUAL (GoF)</small>{texto(p["definicion"])}'
         f'<span class="objetivo"><b>Objetivo:</b> {html.escape(p["objetivo"])}</span></section>',
         f'<section class="band"><h2>En la cafetería</h2><p class="analogia">{html.escape(p["analogia"])}</p></section>',
         f'<section class="band" style="padding-top:0"><div class="galeria" style="grid-template-columns:{columnas}">'
         + "".join(f'<figure style="height:{alto}px"><img src="{ruta_foto(f)}"><figcaption>{html.escape(c)}</figcaption></figure>'
                   for f, c in galeria) + "</div></section>",
         f'<section class="band" style="padding-top:0"><div class="dos"><div class="tarjeta"><h3>PROBLEMA</h3>{texto(p["problema"])}{marcas(p["problema_lista"], "no")}</div>'
         f'<div class="tarjeta"><h3>SOLUCIÓN</h3>{texto(p["solucion"])}{marcas(p["solucion_lista"], "ok")}</div></div></section>',
         '<section class="band" style="padding-top:0"><h2>Paso a paso (funcionamiento)</h2><div class="pasos">'
         + "".join(f'<div class="paso"><div class="num">{i}</div><h3>{html.escape(a)}</h3><p>{html.escape(b)}</p></div>'
                   for i, (a, b) in enumerate(p["funcionamiento"], 1)) + "</div></section>",
         f'<section class="band" style="padding-top:0"><h2>{html.escape(p["tabla_titulo"])}</h2>'
         '<table class="copias"><tr>' + "".join(f"<th>{html.escape(x)}</th>" for x in p["tabla_columnas"]) + '</tr>'
         + "".join(f'<tr><td><code>{html.escape(a)}</code></td><td class="{"prof" if b.isupper() else ""}">{html.escape(b)}</td>'
                   f'<td>{html.escape(c)}</td></tr>' for a, b, c in p["copias"]) + "</table></section>",
         '<section class="band" style="padding-top:0"><h2>Participantes</h2><div class="roles">'
         + "".join(f'<div class="rol"><div class="n">{html.escape(a)}</div><code>{html.escape(b.replace("`", ""))}</code>'
                   f'<p>{html.escape(c.replace("`", ""))}</p></div>' for a, b, c in p["roles"]) + "</div></section>",
         f'<section class="band" style="padding-top:0"><h2>Diagrama de clases UML</h2><div class="uml">'
         f'<img src="{(CARPETA_DOCS / "uml" / "diagrama-clases.svg").as_uri()}"></div></section>',
         '<section class="band" style="padding-top:0"><div class="dos"><div class="tarjeta mas"><h2>Ventajas</h2><ul>'
         + "".join(f"<li>{texto(v)}</li>" for v in p["ventajas"]) + '</ul></div><div class="tarjeta menos"><h2>Limitaciones</h2><ul>'
         + "".join(f"<li>{texto(v)}</li>" for v in p["desventajas"]) + "</ul></div></div></section>",
         f'<section class="band" style="padding-top:0"><h2>El código clave</h2><pre>{html.escape(p["codigo"])}</pre>'
         f'<div class="consola"><h3>{html.escape(p["consola_titulo"])}</h3>'
         f'<pre>{html.escape(chr(10).join(p["consola"]))}</pre></div></section>',
         f'<section class="band cuando"><h2>¿Cuándo usarlo?</h2>{marcas(p["cuando_lista"], "ok")}</section>',
         '<section class="band"><h2>Aplicaciones reales</h2><div class="apps">'
         + "".join(f'<div class="tarjeta"><b>{html.escape(a)}:</b> {html.escape(b)}</div>' for a, b in p["aplicaciones"]) + "</div></section>",
         f'<section class="resumen"><small>EN RESUMEN</small>{html.escape(p["resumen"])}</section>',
         f'<footer class="pie">{pie_creditos([p["foto_principal"]] + [f for f, _ in galeria])}</footer>']
    return documento(f"Infografía · {p['titulo']}", "".join(h))


def buscar_navegador():
    """Devuelve la ruta de Chrome o Chromium, o termina con un mensaje claro."""
    for nombre in ("google-chrome", "chromium", "chromium-browser", "chrome"):
        ruta = shutil.which(nombre)
        if ruta:
            return ruta
    sys.exit("No se encontró Google Chrome ni Chromium para generar los PNG.")


def capturar(navegador, archivo_html, archivo_png):
    """Toma la captura del póster y recorta el espacio vacío inferior."""
    subprocess.run([navegador, "--headless=new", "--no-sandbox", "--disable-gpu", "--hide-scrollbars",
                    "--allow-file-access-from-files", f"--window-size={ANCHO},{ALTO_MAXIMO}",
                    "--virtual-time-budget=5000", f"--screenshot={archivo_png}", archivo_html.as_uri()],
                   check=True, capture_output=True)
    imagen = Image.open(archivo_png).convert("RGB")
    # Se recorta desde abajo mientras la fila sea del color de fondo del papel.
    fondo = (255, 250, 243)
    alto = imagen.height
    pixeles = imagen.load()
    while alto > 1 and all(pixeles[x, alto - 1] == fondo for x in range(0, ANCHO, 20)):
        alto -= 1
    imagen.crop((0, 0, ANCHO, alto)).save(archivo_png, optimize=True)
    return imagen.width, alto


def main():
    """Genera docs/infografia_patron.png."""
    navegador = buscar_navegador()
    # Proyecto de un solo patrón: no se genera portada.
    trabajos = [(clave, poster_patron(clave, p)) for clave, p in CONTENIDO["patrones"].items()]
    for clave, contenido_html in trabajos:
        archivo_html = CARPETA_FUENTES / f"{clave}.html"
        archivo_html.write_text(contenido_html, encoding="utf-8")
        ancho, alto = capturar(navegador, archivo_html, CARPETA_DOCS / f"{clave}.png")
        archivo_html.unlink()      # el HTML intermedio usa rutas absolutas de esta máquina
        print(f"  ✔ docs/{clave}.png ({ancho}×{alto})")


if __name__ == "__main__":
    main()
