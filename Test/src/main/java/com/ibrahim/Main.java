package com.ibrahim;

/// <summary>
/// Cantor Pairing Function
/// In mathematics a pairing function is a process to uniquely encode two natural numbers into a single natural number.
/// [0.5 * (x + y) * (x + y + 1) + y]
/// </summary>
/// <see cref="http://en.wikipedia.org/wiki/Pairing_function#Cantor_pairing_function"/>
/// <see cref="http://mathworld.wolfram.com/PairingFunction.html"/>
/// <see cref="http://stackoverflow.com/questions/919612/mapping-two-integers-to-one-in-a-unique-and-deterministic-way."/>
public class Main {
    public static int PairingFunction(int x, int y) {
        return (((x + y) * (x + y + 1)) / 2) + y;
    }

    /// <summary>
/// To Invert Pairing Function
/// Decodes a single number into two natural numbers
/// </summary>
    public static int[] InvertPairingFunction(int z) {
        var w = (int) (Math.sqrt(8 * z + 1) - 1) / 2;
        var t = (int) (Math.pow(w, 2) + w) / 2;
        var y = (int) (z - t);
        var x = (int) (w - y);
        return new int[]{x, y};
    }


    public static void main(String[] args) {

        System.out.println(InvertPairingFunction(1117351521230712138018973913577999438207604584023574411270731055651690116660126621210406452372193455511679231890885296619233391437679708943269058074630150473545119000387451043856046958795085572859671457083121779090674929844351903437690));
    }
}