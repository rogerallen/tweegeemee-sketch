(ns main
  (:require [clisk.live :refer :all]
            [clisk.core]
            [clisk.patterns])
  (:import [javax.imageio ImageIO]
           [java.io File]
           [javax.swing JFrame]))

(defn tweegeemee-id? [s]
  (and s (string? s) (boolean (re-matches #"^\d{6}_\d{6}_[A-Z]$" s))))

(defn parse-args [args]
  (loop [args args
         opts {:width 720
               :height 720}]
    (if (seq args)
      (let [arg (first args)]
        (cond
          (contains? #{"--help" "-help"} arg)
          (assoc opts :help true)

          (contains? #{"--width" "-w"} arg)
          (recur (nnext args) (assoc opts :width (Long/parseLong (second args))))

          (contains? #{"--height" "-h"} arg)
          (recur (nnext args) (assoc opts :height (Long/parseLong (second args))))

          (contains? #{"--seed" "-s"} arg)
          (recur (nnext args) (assoc opts :seed (Long/parseLong (second args))))

          :else
          (if (tweegeemee-id? arg)
            (recur (next args) (assoc opts :tweegeemee-id arg))
            (recur (next args) (assoc opts :output-filename arg)))))
      opts)))

(defn print-usage []
  (println "Usage: clj -M src/main.clj [options] [tweegeemee-id] [output-filename]")
  (println)
  (println "Options:")
  (println "  -w, --width <pixels>    Width of the generated image (default: 720)")
  (println "  -h, --height <pixels>   Height of the generated image (default: 720)")
  (println "  -s, --seed <number>     Override the random seed")
  (println "  --help                  Show this help message")
  (println)
  (println "Arguments:")
  (println "  tweegeemee-id           An image ID from tweegeemee.com (e.g., 260321_224437_C)")
  (println "  output-filename         Filename to save the image (e.g., output.png).")
  (println "                          If omitted, the image will be shown in a GUI window."))

;; Find images you like on https://www.tweegeemee.com/ and paste the code here to create your own artwork.
(def my-art

  ;; https://www.tweegeemee.com/i/260321_224437_C/code 
  (offset (v* 13.559685184257939 (hue-from-rgb pos)) (adjust-hue (vdivide pos (t (offset (scale (v* [4.6432 1.2129999999999999 1.1195] (radius (theta pos))) plasma) (t (height (v+ (checker pos (scale (vmax pos (normalize pos)) (vfloor (radius (theta pos))))) [-0.1032 -1.9682 -1.8614])))))) (vfrac (length (hue-from-rgb (gradient (polar (height-normal vsnoise))))))))

  ;; https://www.tweegeemee.com/i/260607_044420_D/code
  ;;(offset [-1.3067950075596269 0.9559613140616028] (scale 17.390174591723056 (adjust-hsl (hsl-from-rgb [-2.5279 -0.3152]) (normalize (blue-from-hsl (vmod (gradient (adjust-hsl (blue-from-hsl [-0.4314 -0.9838]) (normalize pos))) (theta (x velvet))))))))

  )

;; If you *really* want to match the original artwork, set the random seed to the value listed in the image's details on the website.
;; This value matches the seed for https://www.tweegeemee.com/i/260321_224437_C
(def random-seed 250112)

(defn fetch-tweegeemee-code [id]
  (let [url (str "https://www.tweegeemee.com/i/" id "/code")]
    (try
      (println "Fetching formula from tweegeemee.com...")
      (slurp url)
      (catch Exception e
        (println "Error fetching code from tweegeemee.com:" (.getMessage e))
        nil))))

(defn fetch-tweegeemee-seed [id]
  (let [url (str "https://www.tweegeemee.com/i/" id)]
    (try
      (println "Fetching seed details from tweegeemee.com...")
      (let [html (slurp url)
            match (re-find #"(?s)Seed:\s*</div>\s*<div[^>]*>(\d+)</div>" html)]
        (if match
          (Long/parseLong (second match))
          (do
            (println "Warning: Could not parse seed from details page. Using default seed.")
            nil)))
      (catch Exception e
        (println "Warning: Error fetching seed page:" (.getMessage e))
        nil))))

(defn parse-and-eval [code-str]
  (try
    (binding [*ns* (find-ns 'main)]
      (eval (read-string code-str)))
    (catch Exception e
      (println "Error evaluating formula:" (.getMessage e))
      nil)))

(defn -main [& args]
  (try
    (let [opts (parse-args args)]
      (cond
        (:help opts)
        (print-usage)

        :else
        (let [tweegeemee-id (:tweegeemee-id opts)
              output-filename (:output-filename opts)
              width (:width opts)
              height (:height opts)
              
              ;; Determine seed
              seed (or (:seed opts)
                       (when tweegeemee-id (fetch-tweegeemee-seed tweegeemee-id))
                       random-seed)
              
              ;; Determine art
              art (if tweegeemee-id
                    (if-let [code-str (fetch-tweegeemee-code tweegeemee-id)]
                      (if-let [evaled-art (parse-and-eval code-str)]
                        evaled-art
                        (do
                          (println "Falling back to default artwork.")
                          my-art))
                      (do
                        (println "Falling back to default artwork.")
                        my-art))
                    my-art)]
          
          (println "Seeding noise generators with seed:" seed)
          (clisk.patterns/seed-perlin-noise! seed)
          (clisk.patterns/seed-simplex-noise! seed)

          (if output-filename
            ;; Save to disk
            (let [output-file (File. output-filename)]
              (println "Generating artwork and saving to:" output-filename)
              (ImageIO/write (clisk.core/image art :width width :height height) "png" output-file)
              (println "Done!")
              (shutdown-agents))

            ;; Show GUI window
            (do
              (println "Generating artwork and launching interactive window...")
              (let [window (clisk.core/show art :width width :height height)]
                (.setDefaultCloseOperation window JFrame/EXIT_ON_CLOSE))
              (println "Window open. Close the window or press Ctrl+C in terminal to exit.")
              (while true (Thread/sleep 1000)))))))
    (catch Exception e
      (println "Error:" (.getMessage e))
      (println "Use --help to see usage instructions.")
      (System/exit 1))))

;; Automatically run if executed as a script
(apply -main *command-line-args*)
