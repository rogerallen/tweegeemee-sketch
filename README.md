# Tweegeemee Sketch

Quickly Make a Tweegeemee Image

## 1. Install Clojure

See the playlist of [Clojure Zero To REPL Videos from ClojureTV](https://www.youtube.com/playlist?list=PLZdCLR02grLrV9DixP5NEMT7gNaUWMIOl). It has Linux, MacOS, Windows and Windows WSL videos.

Get to the point of running a clojure repl.  I'm going to give instructions for a bare terminal, not within VS Code, just for simplicity.  

## 2. Create a minimal Clojure Project

Run the main code in the repo

```sh
clj -M src/main.clj
```

Will bring up a window showing a tweegeemee image.

If you'd rather see it as a PNG file, add the filename at the end.

```sh
clj -M src/main.clj output.png
```

## 3. Try your favorite Tweegeemee Images

Go to https://www.tweegeemee.com, wander about to find your favorite image.

See this part of the `main.clj` file:

```clojure
;; Find images you like on https://www.tweegeemee.com/ and paste the code here to create your own artwork.
(def my-art

  ;; https://www.tweegeemee.com/i/260321_224437_C/code 
  (offset (v* 13.559685184257939 (hue-from-rgb pos)) (adjust-hue (vdivide pos (t (offset (scale (v* [4.6432 1.2129999999999999 1.1195] (radius (theta pos))) plasma) (t (height (v+ (checker pos (scale (vmax pos (normalize pos)) (vfloor (radius (theta pos))))) [-0.1032 -1.9682 -1.8614])))))) (vfrac (length (hue-from-rgb (gradient (polar (height-normal vsnoise))))))))

  ;; https://www.tweegeemee.com/i/260607_044420_D/code
  ;;(offset [-1.3067950075596269 0.9559613140616028] (scale 17.390174591723056 (adjust-hsl (hsl-from-rgb [-2.5279 -0.3152]) (normalize (blue-from-hsl (vmod (gradient (adjust-hsl (blue-from-hsl [-0.4314 -0.9838]) (normalize pos))) (theta (x velvet))))))))

  )
```

Go into an image page, add "/code" to the URL to see the code and copy-paste it into the `main.clj` file and comment out the other code.

