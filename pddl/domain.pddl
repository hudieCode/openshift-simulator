(define (domain openshift-simulator)
    (:requirements :strips :typing :negative-preconditions :disjunctive-preconditions)
    (:types
        node - object
        pod - object
    )

    (:predicates
        (pending-state ?p - pod)
        (bound-state ?p - pod)
        (running-state ?p - pod)
        (failed-state ?p - pod)
        (ready-state ?n - node)
        (assigned-to ?p - pod ?n - node)
        (start-up-ready ?p - pod)
    )

    (:action schedule_pod
        :parameters (?p - pod ?n - node)
        :precondition (and 
            (pending-state ?p)
            (ready-state ?n)
           (not (assigned-to ?p ?n))
        )
        :effect (and 
            (not (pending-state ?p))
            (bound-state ?p)
            (assigned-to ?p ?n)
        )
    )

    (:action pod_ready
        :parameters (?p - pod ?n - node)
        :precondition (and
            (bound-state ?p)
            (assigned-to ?p ?n)
            (ready-state ?n)
            (not (start-up-ready ?p))
        )
        :effect (and
            (start-up-ready ?p)
        )
    )

    (:action reschedule_pod
        :parameters (?p - pod ?n1 ?n2 - node)
        :precondition (and 
            (not (ready-state ?n1))
            (ready-state ?n2)
            (assigned-to ?p ?n1)
            (or (bound-state ?p) (running-state ?p))
        )
        :effect (and 
            (not (assigned-to ?p ?n1))
            (assigned-to ?p ?n2)
        )
    )
    
    (:action delete_pod
        :parameters (?p - pod ?n - node)
        :precondition (and 
            (failed-state ?p)
            (assigned-to ?p ?n)
        )
        :effect (and 
            (not (failed-state ?p))
            (not (assigned-to ?p ?n))
            (pending-state ?p)
        )
    )
    
    (:action restart_pod
        :parameters (?p - pod ?n - node)
        :precondition (and 
            (failed-state ?p)
            (assigned-to ?p ?n)
            (ready-state ?n)
        )
        :effect (and 
            (not (failed-state ?p))
            (not (assigned-to ?p ?n))
            (pending-state ?p)
        )
    )

    (:action evict_pod
        :parameters (?p - pod ?n - node)
        :precondition (and
            (failed-state ?p)
            (assigned-to ?p ?n)
            (not (ready-state ?n))
        )
        :effect (and
            (not (failed-state ?p))
            (not (assigned-to ?p ?n))
            (pending-state ?p)
        )
    )

    (:action transition-bound-to-running
        :parameters (?p - pod ?n - node)
        :precondition (and
            (bound-state ?p)
            (start-up-ready ?p)
            (assigned-to ?p ?n)
            (ready-state ?n)
        )
        :effect (and 
            (not (bound-state ?p))
            (running-state ?p)
        )
    )
   
)