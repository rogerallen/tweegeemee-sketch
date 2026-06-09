# Tweegeemee Sketch

Quickly Make a Tweegeemee Image

## 1. Install Clojure

See the YouTube playlist [Clojure Zero To REPL Videos from ClojureTV](https://www.youtube.com/playlist?list=PLZdCLR02grLrV9DixP5NEMT7gNaUWMIOl) for instructions. It has Linux, MacOS, Windows and Windows WSL videos that walk you through installing Clojure and getting an IDE set up.

For simplicity, I'm going to give instructions below for a bare terminal, not for running within VS Code.  You'll just need `clojure` and `clj` on your PATH.  Feel free to use VS Code  and Calva, but if you find that confusing, you can ignore it for now.

## 2. Run Clojure, See an Example

Run the main code in the repo to bring up a window showing an example tweegeemee image matching [this one](https://www.tweegeemee.com/i/260321_224437_C).

```sh
clj -M src/main.clj
```

If you'd rather save the image to a PNG file, add the filename at the end.

```sh
clj -M src/main.clj output.png
```

### Advanced Options

You can see all available flags and options by running:

```sh
clj -M src/main.clj --help
```

You can customize the output width, height, or seed using command-line arguments:

```sh
# Generate a high-resolution 1920x1080 image with a specific seed
clj -M src/main.clj -w 1920 -h 1080 -s 123456 output.png
```

## 3. Try your favorite Tweegeemee Images

You can download and render any image from Tweegeemee dynamically by passing its ID as the first argument:

```sh
# Fetch and show the image in a GUI window
clj -M src/main.clj 260607_044420_D

# Fetch and save the image to a file
clj -M src/main.clj 260607_044420_D output.png
```

Alternatively, you can manually paste the Clojure code from the website:


Go to https://www.tweegeemee.com, wander about to find your favorite image.  

See this part of the `main.clj` file for the region to update:

```clojure
;; Find images you like on https://www.tweegeemee.com/ and paste the code here to create your own artwork.
(def my-art

  ;; https://www.tweegeemee.com/i/260321_224437_C/code 
  (offset (v* 13.559685184257939 (hue-from-rgb pos)) (adjust-hue (vdivide pos (t (offset (scale (v* [4.6432 1.2129999999999999 1.1195] (radius (theta pos))) plasma) (t (height (v+ (checker pos (scale (vmax pos (normalize pos)) (vfloor (radius (theta pos))))) [-0.1032 -1.9682 -1.8614])))))) (vfrac (length (hue-from-rgb (gradient (polar (height-normal vsnoise))))))))

  ;; https://www.tweegeemee.com/i/260607_044420_D/code
  ;;(offset [-1.3067950075596269 0.9559613140616028] (scale 17.390174591723056 (adjust-hsl (hsl-from-rgb [-2.5279 -0.3152]) (normalize (blue-from-hsl (vmod (gradient (adjust-hsl (blue-from-hsl [-0.4314 -0.9838]) (normalize pos))) (theta (x velvet))))))))

  )
```

When you find an image you like, just add `/code` to the URL to display the the clojure code that creates it. Copy and paste that code into the `(def my-art ...` statement to assign the code to the variable `my-art`. Be sure to comment out (using `;;`) any other code inside that statement.  When you run the program `my-art` will be rendered.

If you *really* want to match the original artwork, set the `random-seed` variable in the code to the value listed in the image's details on the website.  Otherwise it may only be close to the original, but not exactly the same.
