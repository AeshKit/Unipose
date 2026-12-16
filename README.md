<p align="left">
  <img 
    src="https://raw.githubusercontent.com/AeshKit/Unipose/gallery/iconBig.png"
    width="260"
    style="image-rendering: pixelated;">
</p>

# Unipose

Linux unicode composition in minecraft

This works on any OS, not just Linux

## What ?

So you know how you can do ctrl+shift+u in Linux to specify a UTF hex code ? Very fun for troling the hell out of your programming buddies if you've memorized the lookalikesː

![Putting u2d0 in place of ':'](https://raw.githubusercontent.com/AeshKit/Unipose/gallery/Screenshot_20260910_192402.png)
![Wow, unreadable error](https://raw.githubusercontent.com/AeshKit/Unipose/gallery/Screenshot_20260910_192500.png)

I actually replaced two symbols with lookalikes, not just the colon. Pretty effective innit ?

Anyways, some people actually find this useful since they can type characters that aren't on AltGr without changing keyboard layouts. For some reason though this just doesn't work in minecraft, so I've implemented it into minecraft itself.

![I want my B to look like в with u432](https://raw.githubusercontent.com/AeshKit/Unipose/gallery/b.png)

Yes, this means that you can use Linux unicode composition in Minecraft on WindowsOS and MacOS, although this is ultimately useless in Windows as you can do the numpad trick to type in your own UTF code.

## Usage

In a text box or sign GUI, press `ctrl + shift + u` and you will see either an underlined u [ text box ], or a u with the code displayed above [ sign ]. Type in your hex code and confirm with space or enter to enter in the corresponding Unicode character. Many of the same shortcuts and quirks of Linux Unicode composition are present in this version for parity.

## Installation

You can install this mod directly in your favorite launcher through [Modrinth](https://modrinth.com/mod/unipose), or grab the latest jar from [releases](https://github.com/AeshKit/Unipose/releases), and put it into your /mods/ folder.

You can also get this mod on [Curseforge](https://www.curseforge.com/minecraft/mc-mods/unipose), if that's your thing.

## License

```
Unipose: Unicode Composition in Minecraft
Copyright (C) 2026  AeshKai

This program is free software; you can redistribute it and/or
modify it under the terms of the GNU General Public License
as published by the Free Software Foundation; version 2 of the
License.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program; if not, see
<https://www.gnu.org/licenses/>.
```
