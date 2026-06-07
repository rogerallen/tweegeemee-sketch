(ns main
  (:require [clisk.core :refer [show image]]
            [clisk.live :refer :all])
  (:import [javax.imageio ImageIO]
           [java.io File]))

(println "Generating artwork...")

;; Find images you like on https://www.tweegeemee.com/ and paste the code here to create your own artwork.
(def my-art

  ;; https://www.tweegeemee.com/i/260321_224437_C/code 
  (offset (v* 13.559685184257939 (hue-from-rgb pos)) (adjust-hue (vdivide pos (t (offset (scale (v* [4.6432 1.2129999999999999 1.1195] (radius (theta pos))) plasma) (t (height (v+ (checker pos (scale (vmax pos (normalize pos)) (vfloor (radius (theta pos))))) [-0.1032 -1.9682 -1.8614])))))) (vfrac (length (hue-from-rgb (gradient (polar (height-normal vsnoise))))))))

  ;; https://www.tweegeemee.com/i/260607_044420_D/code
  ;;(offset [-1.3067950075596269 0.9559613140616028] (scale 17.390174591723056 (adjust-hsl (hsl-from-rgb [-2.5279 -0.3152]) (normalize (blue-from-hsl (vmod (gradient (adjust-hsl (blue-from-hsl [-0.4314 -0.9838]) (normalize pos))) (theta (x velvet))))))))

  )

;; Get the first argument from the command line, if it exists
(let [output-filename (first *command-line-args*)]
  
  (if output-filename
    
    ;; A filename was provided -> Save to disk
    (let [output-file (File. output-filename)]
      (println "Saving artwork to:" output-filename)
      (ImageIO/write (image my-art :width 720 :height 720) "png" output-file)
      (println "Done!")
      (shutdown-agents))
    
    ;; No arguments provided -> Show GUI window
    (do
      (println "Launching interactive window...")
      (show my-art :width 720 :height 720)
      (println "Window open. Press Ctrl+C in terminal to exit.")
      (while true (Thread/sleep 1000)))))

