IsorythmicMotet {
	var tenor, tenTalea, tenColor, tenTempo;
	var contratenor, conTalea, conColor, conTempo;
	var motetus, motTalea, motColor, motTempo;
	var triplum, triTalea, triColor, triTempo;
	var scala;


	*new {
    | tenTalea = #[0.5, 1, 2, 1], tenColor = #[0,2,3,5], tenTempo = 1.0,
      conTalea = #[0.5, 1, 2, 1], conColor = #[0,2,3,5], conTempo = 1.0,
      motTalea = #[0.5, 1, 2, 1], motColor = #[0,2,3,5], motTempo = 1.0,
      triTalea = #[0.5, 1, 2, 1], triColor = #[0,2,3,5], triTempo = 1.0,
      scala = nil |

    ^super.new.init(
        tenTalea, tenColor, tenTempo,
        conTalea, conColor, conTempo,
        motTalea, motColor, motTempo,
        triTalea, triColor, triTempo,
        scala
    );
}


	init{| tenTaleaArg, tenColorArg, tenTempoArg, conTaleaArg, conColorArg, conTempoArg, motTaleaArg, motColorArg, motTempoArg, triTaleaArg, triColorArg, triTempoArg, scalaArg = nil |
		tenTalea = tenTaleaArg;
		tenColor = tenColorArg;
		tenTempo = tenTempoArg;
		conTalea =  conTaleaArg;
		conColor = conColorArg;
		conTempo = conTempoArg;
		motTalea =  motTaleaArg;
		motColor = motColorArg;
		motTempo =  motTempoArg;
		triTalea = triTaleaArg;
		triColor =  triColorArg;
		triTempo = triTempoArg;
    scala = if (scalaArg.isNil) {
        [0, 2, 4, 5, 7, 9, 11] // Standard: Dur-Tonleiter
    } {
        case
        { scalaArg === \major } { [0, 2, 4, 5, 7, 9, 11] }
        { scalaArg === \minor } { [0, 2, 3, 5, 7, 8, 10] }
        { scalaArg === \dorian } { [0, 2, 3, 5, 7, 9, 10] }
        { scalaArg === \phrygian } { [0, 1, 3, 5, 7, 8, 10] }
        { scalaArg === \lydian } { [0, 2, 4, 6, 7, 9, 11] }
        { scalaArg === \mixolydian } { [0, 2, 4, 5, 7, 9, 10] }
        { scalaArg === \locrian } { [0, 1, 3, 5, 6, 8, 10] }
        { scalaArg === \chromatic } { [0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11] }
        { scalaArg.isKindOf(Array) } { scalaArg }
        { [0, 2, 4, 5, 7, 9, 11] } // Fallback: Dur-Tonleiter
    };
		 this.generateTenor;
        this.generateContratenor;
        this.generateMotetus;
        this.generateTriplum;
		^this
	}

	snapToScala { |midiInput|
		var processNote = { |midi|
        var root = scala.first;
        var mod = (midi - root) % 12;
        var nearest = scala.sort { |a, b| (a - mod).abs < (b - mod).abs }.first;
        ^midi - mod + nearest
    };
    if (midiInput.isKindOf(Array)) {
        ^midiInput.collect { |midi| processNote.value(midi) }
    } {
        ^processNote.value(midiInput)
    }
}

generateTenor {
    tenor = Pbind(
        \instrument, \default,
        \midinote, Pfunc { |ev|
            var col = tenColor.next;
            var midiNote = col + 60;
            if (scala.notNil) {
                this.snapToScala(midiNote)
            } {
                midiNote
            }
        },
        \dur, Pseq(tenTalea) * tenTempo,
        \amp, 0.3,
        \legato, 1.2
    );
}



	generateContratenor {
		contratenor = Pbind(
			\instrument, \default,
			\midinote, Pfunc { |ev|
                var col  = conColor.next;
                var midiNote = col + 60;
            if (scala.notNil) {
                this.snapToScala(midiNote)
            } {
                midiNote
            }
            },
			\dur, Pseq(conTalea) * conTempo,
			\amp, 0.3,
			\legato, 1.2
		);
	}

	generateMotetus {
		motetus = Pbind(
			\instrument, \default,
			\midinote, Pfunc { |ev|
                var col = motColor.next;
               var midiNote = col + 60;
            if (scala.notNil) {
                this.snapToScala(midiNote)
            } {
                midiNote
            }
            },
			\dur, Pseq(motTalea) * motTempo,
			\amp, 0.3,
			\legato, 1.2
		);
	}

		generateTriplum {
		triplum = Pbind(
			\instrument, \default,
			\midinote, Pfunc { |ev|
                var col = triColor.next;
                var midiNote = col + 60;
            if (scala.notNil) {
                this.snapToScala(midiNote)
            } {
                midiNote
            }
            },
			\dur, Pseq(triTalea) * triTempo,
			\amp, 0.3,
			\legato, 1.2
		);
	}

	  play {
        Ppar([tenor, contratenor, motetus, triplum]).play;
    }

}