#!/usr/bin/env python3
"""Optional desktop helper; weights are downloaded by the upstream library."""
import argparse
from pathlib import Path

PROMPTS = {
    'sea': 'Natural distant ocean waves against a wooden sailing ship, no voices or music',
    'rain': 'Gentle natural rainfall on wooden deck, no voices or music',
    'wind': 'Wind through sails, soft distant gusts, no voices or music',
    'thunder': 'One distant rolling thunderclap, natural decay, no music',
    'gulls': 'Distant seagull calls over open sea, no voices or music',
    'rigging': 'Old sailing ship rigging and wooden ropes creaking irregularly, no music',
    'whale': 'Single distant whale exhalation and water spray, realistic, no music',
    'steps': 'Uneven footsteps on wooden deck, alternating wooden peg leg knock and boot, no voices or music',
}

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--cue', choices=['all', *PROMPTS], default='all')
    parser.add_argument('--prompt', help='Override prompt for a single cue')
    parser.add_argument('--out', type=Path, default=Path('generated-sounds'))
    parser.add_argument('--seconds', type=int, choices=range(1,12), default=8)
    parser.add_argument('--device', choices=['auto','cpu','cuda'], default='auto')
    args = parser.parse_args()
    if args.prompt and args.cue == 'all':
        parser.error('--prompt requires one --cue')
    import torch
    import wave
    from stable_audio_tools import get_pretrained_model
    from stable_audio_tools.inference.generation import generate_diffusion_cond
    device = ('cuda' if torch.cuda.is_available() else 'cpu') if args.device == 'auto' else args.device
    model, config = get_pretrained_model('stabilityai/stable-audio-open-small')
    model = model.to(device).eval()
    sr = int(config['sample_rate'])
    args.out.mkdir(parents=True, exist_ok=True)
    for cue in (PROMPTS if args.cue == 'all' else [args.cue]):
        print('Generating', cue, flush=True)
        with torch.inference_mode():
            audio = generate_diffusion_cond(model, steps=8, cfg_scale=1.0,
                conditioning=[{'prompt': args.prompt or PROMPTS[cue], 'seconds_total': args.seconds}],
                sample_size=config['sample_size'], sampler_type='pingpong', device=device)[0]
        audio = audio.float().cpu()[:, :sr*args.seconds]
        audio = (audio / audio.abs().max().clamp_min(1e-8) * 0.75).clamp(-1,1)
        fade = min(sr//10, audio.shape[-1]//2)
        if fade:
            ramp = torch.linspace(0,1,fade)
            audio[:,:fade] *= ramp
            audio[:,-fade:] *= ramp.flip(0)
        pcm = (audio.T.contiguous()*32767).to(torch.int16).numpy().astype('<i2').tobytes()
        with wave.open(str(args.out / (cue+'.wav')), 'wb') as f:
            f.setnchannels(audio.shape[0]); f.setsampwidth(2); f.setframerate(sr); f.writeframes(pcm)

if __name__ == '__main__':
    main()
