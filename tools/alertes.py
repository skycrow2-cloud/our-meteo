#!/usr/bin/env python3
"""Our Météo : envoie les nouvelles alertes météo sur GSM via ntfy.

Lancé chaque heure par .github/workflows/alertes.yml. Pour chaque lieu de alertes.json,
calcule les mêmes alertes que computeAlerts() dans index.html (vent, pluie, orages, verglas,
neige, brouillard, froid, gel, chaleur, UV, pollution) et publie sur le canal ntfy du lieu
celles qui apparaissent ou montent de niveau. Mémoire : .etat/alertes.json (cache GitHub Actions) ;
une alerte absente depuis 12 h est oubliée et pourra être renvoyée.
"""
import json, os, sys, urllib.parse, urllib.request
from datetime import datetime, timedelta, timezone

ICI = os.path.dirname(os.path.abspath(__file__))
CONF = os.path.join(ICI, '..', 'alertes.json')
ETAT = os.environ.get('ALERTES_ETAT', os.path.join(ICI, '..', '.etat', 'alertes.json'))
SITE = 'https://skycrow2-cloud.github.io/our-meteo/'
NIV = ['', 'jaune', 'orange', 'rouge']
TAG = ['', 'yellow_circle', 'orange_circle', 'red_circle']
PRIO = [3, 3, 4, 5]
OUBLI = timedelta(hours=12)


def get(url):
    with urllib.request.urlopen(urllib.request.Request(url, headers={'User-Agent': 'OurMeteo-alertes'}), timeout=30) as r:
        return json.load(r)


def alertes(lat, lon):
    q = f'latitude={lat}&longitude={lon}&timezone=auto'
    fc = get('https://api.open-meteo.com/v1/forecast?' + q + '&current=temperature_2m&hourly=wind_gusts_10m'
             '&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum,uv_index_max&forecast_days=3')
    try:
        aqi = get('https://air-quality-api.open-meteo.com/v1/air-quality?' + q + '&current=european_aqi')['current']['european_aqi']
    except Exception:
        aqi = None
    h, d, out = fc['hourly'], fc['daily'], []
    add = lambda lvl, t, txt: out.append((lvl, t, txt))
    cur = fc['current']['time'][:13]
    i0 = next((i for i, x in enumerate(h['time']) if x >= cur), 0)
    g = [(v, h['time'][i0 + k]) for k, v in enumerate(h['wind_gusts_10m'][i0:i0 + 24]) if v is not None]
    if g:
        gm, gt = max(g)
        if gm >= 60:
            add(3 if gm >= 100 else 2 if gm >= 80 else 1, 'Vent violent', f"Rafales jusqu'à {round(gm)} km/h vers {gt[11:16]}")
    pr = max(d['precipitation_sum'][0] or 0, d['precipitation_sum'][1] or 0)
    if pr >= 15:
        add(3 if pr >= 50 else 2 if pr >= 30 else 1, 'Fortes pluies', f"Jusqu'à {pr:.0f} mm en une journée")
    codes = [c for c in d['weather_code'][:2] if c is not None]
    if any(c >= 95 for c in codes):
        grele = any(c >= 96 for c in codes)
        add(3 if grele else 2, 'Orages', 'Orages avec grêle possibles' if grele else 'Orages prévus')
    if any(c in (56, 57, 66, 67) for c in codes):
        add(2, 'Verglas', 'Pluie ou bruine verglaçante prévue')
    if any(c in (71, 73, 75, 77, 85, 86) for c in codes):
        add(2 if any(c in (75, 86) for c in codes) else 1, 'Neige', 'Chutes de neige prévues')
    if any(c in (45, 48) for c in codes):
        add(1, 'Brouillard', 'Brouillard givrant' if 48 in codes else 'Visibilité réduite')
    tn = min(d['temperature_2m_min'][:2])
    tx = max(d['temperature_2m_max'][:2])
    if tn <= -5:
        add(2 if tn <= -10 else 1, 'Grand froid', f'Minimum {round(tn)}°')
    elif tn <= 0:
        add(1, 'Gel', f'Minimum {round(tn)}° : risque de gel')
    if tx >= 30:
        add(2 if tx >= 35 else 1, 'Chaleur', f'Maximum {round(tx)}°')
    uv = d['uv_index_max'][0] or 0
    if uv >= 8:
        add(2 if uv >= 11 else 1, 'UV élevés', f'Indice UV {uv:.0f} : protection indispensable')
    if aqi is not None and aqi > 80:
        add(2 if aqi > 100 else 1, 'Pollution', f"Indice qualité de l'air {aqi}")
    return sorted(out, key=lambda a: -a[0])


def envoyer(canal, lieu, lvl, titre, txt):
    q = urllib.parse.urlencode({'lat': lieu['lat'], 'lon': lieu['lon'], 'n': lieu['nom']})
    # Toucher l'alerte ouvre l'appli Android Our Météo (APK ≥ 1.6.0) ; le bouton « Navigateur » ouvre le site
    body = {'topic': canal, 'title': f"{titre} ({NIV[lvl]}) · {lieu['nom']}", 'message': txt,
            'priority': PRIO[lvl], 'tags': [TAG[lvl]], 'click': 'ourmeteo://open?' + q,
            'actions': [{'action': 'view', 'label': 'Navigateur', 'url': SITE + '?' + q}],
            'icon': SITE + 'icons/icon-192.png'}
    req = urllib.request.Request('https://ntfy.sh/', data=json.dumps(body).encode(),
                                 headers={'Content-Type': 'application/json'}, method='POST')
    urllib.request.urlopen(req, timeout=30).read()


def main():
    conf = json.load(open(CONF, encoding='utf-8'))
    nmin = conf.get('niveau_min', 1)
    try:
        etat = json.load(open(ETAT, encoding='utf-8'))
    except Exception:
        etat = {}
    now = datetime.now(timezone.utc)
    sec = os.environ.get('NTFY_TEST')
    if os.environ.get('ALERTE_TEST'):  # lancement manuel « test » : une fausse alerte, sans toucher à la mémoire
        for lieu in conf['lieux']:
            envoyer(lieu['canal'], lieu, 2, 'TEST Vent violent', "Rafales jusqu'à 85 km/h vers 15:00 (alerte de test)")
        return
    for lieu in conf['lieux']:
        canal = lieu['canal']
        mem = etat.setdefault(canal, {})
        try:
            liste = alertes(lieu['lat'], lieu['lon'])
        except Exception as e:
            print('Erreur', lieu['nom'], e, file=sys.stderr)
            continue
        for lvl, t, txt in liste:
            prev = mem.get(t)
            if lvl >= nmin and (not prev or lvl > prev['lvl']):
                print('Envoi', canal, t, NIV[lvl], txt)
                if not sec:
                    envoyer(canal, lieu, lvl, t, txt)
            mem[t] = {'lvl': max(lvl, prev['lvl']) if prev else lvl, 'vu': now.isoformat()}
        for t in list(mem):
            if now - datetime.fromisoformat(mem[t]['vu']) > OUBLI:
                del mem[t]
    os.makedirs(os.path.dirname(ETAT), exist_ok=True)
    json.dump(etat, open(ETAT, 'w', encoding='utf-8'), ensure_ascii=False, indent=1)


if __name__ == '__main__':
    main()
